package com.uiam.file.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.uiam.file.common.R;
import com.uiam.file.entity.FileInfo;
import com.uiam.file.repository.FileInfoRepository;
import com.uiam.file.service.FileService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 文件上传 / 下载 / 预览接口
 */
@RestController
@RequestMapping("/file")
@SaCheckLogin
public class FileController {

    private final FileService fileService;
    private final FileInfoRepository fileInfoRepository;

    public FileController(FileService fileService, FileInfoRepository fileInfoRepository) {
        this.fileService = fileService;
        this.fileInfoRepository = fileInfoRepository;
    }

    /** 单文件直传 */
    @PostMapping("/upload")
    public R<FileInfo> upload(@RequestParam("file") MultipartFile file) throws Exception {
        return R.ok(fileService.upload(file));
    }

    /** 分片上传 */
    @PostMapping("/chunk/upload")
    public R<Void> uploadChunk(@RequestParam("uploadId") String uploadId,
                               @RequestParam("chunkIndex") int chunkIndex,
                               @RequestParam("file") MultipartFile file) throws Exception {
        fileService.uploadChunk(uploadId, chunkIndex, file);
        return R.ok(null);
    }

    /** 查询已上传分片（断点续传） */
    @GetMapping("/chunk/status")
    public R<List<Integer>> chunkStatus(@RequestParam("uploadId") String uploadId) {
        return R.ok(fileService.uploadedChunks(uploadId));
    }

    /** 合并分片，完成上传 */
    @PostMapping("/chunk/complete")
    public R<FileInfo> complete(@RequestBody Map<String, Object> body) throws Exception {
        String uploadId = (String) body.get("uploadId");
        String fileName = (String) body.get("fileName");
        int totalChunks = (int) body.get("totalChunks");
        long totalSize = ((Number) body.get("totalSize")).longValue();
        String contentType = (String) body.get("contentType");
        String md5 = (String) body.get("md5");
        return R.ok(fileService.complete(uploadId, fileName, totalChunks, totalSize, contentType, md5));
    }

    /** 文件列表 */
    @GetMapping("/page")
    public R<Page<FileInfo>> page(@RequestParam(defaultValue = "1") int pageNum,
                                  @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(fileService.page(pageNum, pageSize));
    }

    /** 下载 */
    @GetMapping("/download/{id}")
    public ResponseEntity<InputStreamResource> download(@PathVariable Long id) throws Exception {
        FileInfo info = fileInfoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("文件不存在"));
        InputStream in = fileService.download(info);
        String encodedName = URLEncoder.encode(info.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(in));
    }

    /** 预览（本地存储通过此接口流式读取；MinIO/OSS 用预签名 URL） */
    @GetMapping("/preview")
    public ResponseEntity<InputStreamResource> preview(@RequestParam("key") String key) throws Exception {
        InputStream in = fileService.preview(key);
        MediaType mediaType = guessMediaType(key);
        return ResponseEntity.ok().contentType(mediaType).body(new InputStreamResource(in));
    }

    /** 获取预览/下载地址（MinIO/OSS 预签名 URL） */
    @GetMapping("/url/{id}")
    public R<Map<String, Object>> url(@PathVariable Long id) throws Exception {
        FileInfo info = fileInfoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("文件不存在"));
        String url = fileService.getAccessUrl(info, 3600);
        return R.ok(Map.of("url", url, "fileName", info.getFileName()));
    }

    /** 删除文件 */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        fileService.delete(id);
        return R.ok(null);
    }

    private MediaType guessMediaType(String key) {
        String lower = key.toLowerCase();
        if (lower.endsWith(".png")) return MediaType.IMAGE_PNG;
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return MediaType.IMAGE_JPEG;
        if (lower.endsWith(".gif")) return MediaType.IMAGE_GIF;
        if (lower.endsWith(".pdf")) return MediaType.APPLICATION_PDF;
        if (lower.endsWith(".mp4")) return MediaType.parseMediaType("video/mp4");
        if (lower.endsWith(".mp3")) return MediaType.parseMediaType("audio/mpeg");
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}
