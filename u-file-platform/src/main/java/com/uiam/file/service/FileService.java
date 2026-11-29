package com.uiam.file.service;

import com.uiam.file.entity.FileInfo;
import com.uiam.file.entity.UploadChunk;
import com.uiam.file.repository.FileInfoRepository;
import com.uiam.file.repository.UploadChunkRepository;
import com.uiam.file.storage.StorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class FileService {

    private final StorageService storageService;
    private final FileInfoRepository fileInfoRepository;
    private final UploadChunkRepository uploadChunkRepository;

    public FileService(StorageService storageService,
                       FileInfoRepository fileInfoRepository,
                       UploadChunkRepository uploadChunkRepository) {
        this.storageService = storageService;
        this.fileInfoRepository = fileInfoRepository;
        this.uploadChunkRepository = uploadChunkRepository;
    }

    /** 上传单个文件（小文件直传） */
    public FileInfo upload(MultipartFile file) throws Exception {
        String objectKey = generateObjectKey(file.getOriginalFilename());
        storageService.putObject(objectKey, file.getInputStream(), file.getSize(), file.getContentType());
        return saveFileInfo(file.getOriginalFilename(), objectKey, file.getSize(), file.getContentType(), null);
    }

    /** 上传分片 */
    public void uploadChunk(String uploadId, int chunkIndex, MultipartFile file) throws Exception {
        String chunkKey = chunkKey(uploadId, chunkIndex);
        storageService.putChunk(chunkKey, file.getInputStream(), file.getSize());

        UploadChunk chunk = new UploadChunk();
        chunk.setUploadId(uploadId);
        chunk.setChunkIndex(chunkIndex);
        chunk.setChunkKey(chunkKey);
        chunk.setSize(file.getSize());
        chunk.setCreateTime(LocalDateTime.now());
        uploadChunkRepository.save(chunk);
    }

    /** 查询已上传的分片索引（断点续传） */
    public List<Integer> uploadedChunks(String uploadId) {
        return uploadChunkRepository.findByUploadIdOrderByChunkIndexAsc(uploadId)
                .stream().map(UploadChunk::getChunkIndex).toList();
    }

    /** 合并分片，完成上传 */
    @Transactional
    public FileInfo complete(String uploadId, String fileName, int totalChunks, long totalSize,
                             String contentType, String md5) throws Exception {
        // 秒传：相同 md5 的文件已存在，直接返回
        if (md5 != null && !md5.isBlank()) {
            FileInfo exist = fileInfoRepository.findFirstByMd5(md5).orElse(null);
            if (exist != null) {
                cleanupChunks(uploadId);
                return exist;
            }
        }

        List<UploadChunk> chunks = uploadChunkRepository.findByUploadIdOrderByChunkIndexAsc(uploadId);
        if (chunks.size() != totalChunks) {
            throw new IllegalStateException("分片未上传完整，已上传 " + chunks.size() + "/" + totalChunks);
        }

        String objectKey = generateObjectKey(fileName);
        List<String> chunkKeys = chunks.stream().map(UploadChunk::getChunkKey).toList();
        storageService.mergeChunks(objectKey, chunkKeys);

        cleanupChunks(uploadId);
        return saveFileInfo(fileName, objectKey, totalSize, contentType, md5);
    }

    /** 下载 */
    public InputStream download(FileInfo fileInfo) throws Exception {
        return storageService.getObject(fileInfo.getObjectKey());
    }

    /** 预览（按 key 读取，用于本地存储内部预览） */
    public InputStream preview(String key) throws Exception {
        return storageService.getObject(key);
    }

    /** 获取预览/下载 URL */
    public String getAccessUrl(FileInfo fileInfo, long expireSeconds) throws Exception {
        return storageService.getAccessUrl(fileInfo.getObjectKey(), expireSeconds);
    }

    /** 分页列表 */
    public Page<FileInfo> page(int pageNum, int pageSize) {
        return fileInfoRepository.findAll(
                PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime")));
    }

    /** 删除文件 */
    public void delete(Long id) {
        FileInfo info = fileInfoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("文件不存在"));
        try {
            storageService.deleteObject(info.getObjectKey());
        } catch (Exception ignored) {
            // 存储删除失败也删除元数据（容错）
        }
        fileInfoRepository.deleteById(id);
    }

    private void cleanupChunks(String uploadId) {
        List<UploadChunk> chunks = uploadChunkRepository.findByUploadIdOrderByChunkIndexAsc(uploadId);
        // 删除分片对象（容错）
        for (UploadChunk c : chunks) {
            try {
                storageService.deleteObject(c.getChunkKey());
            } catch (Exception ignored) {
            }
        }
        uploadChunkRepository.deleteByUploadId(uploadId);
    }

    private FileInfo saveFileInfo(String fileName, String objectKey, long size, String contentType, String md5) {
        FileInfo info = new FileInfo();
        info.setFileName(fileName);
        info.setObjectKey(objectKey);
        info.setStorageType(storageService.getType());
        info.setContentType(contentType);
        info.setSize(size);
        info.setMd5(md5);
        info.setStatus(1);
        info.setCreateTime(LocalDateTime.now());
        return fileInfoRepository.save(info);
    }

    private String chunkKey(String uploadId, int chunkIndex) {
        return "chunks/" + uploadId + "/" + chunkIndex;
    }

    private String generateObjectKey(String fileName) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String safeName = fileName == null ? "file" : fileName.replace("\\", "/").replace("..", "");
        return "files/" + date + "/" + UUID.randomUUID() + "-" + safeName;
    }
}
