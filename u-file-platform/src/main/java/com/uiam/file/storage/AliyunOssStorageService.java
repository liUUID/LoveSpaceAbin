package com.uiam.file.storage;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.PutObjectRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.util.Date;
import java.util.List;

/**
 * 阿里云 OSS 存储实现。
 */
@Component
@ConditionalOnProperty(name = "file.storage.type", havingValue = "aliyun")
public class AliyunOssStorageService implements StorageService {

    private final OSS client;
    private final String bucket;

    public AliyunOssStorageService(@Value("${file.storage.aliyun.endpoint}") String endpoint,
                                   @Value("${file.storage.aliyun.access-key-id}") String accessKeyId,
                                   @Value("${file.storage.aliyun.access-key-secret}") String accessKeySecret,
                                   @Value("${file.storage.aliyun.bucket}") String bucket) {
        this.client = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        this.bucket = bucket;
    }

    @Override
    public String getType() {
        return "aliyun";
    }

    @Override
    public void putObject(String key, InputStream in, long size, String contentType) throws Exception {
        client.putObject(new PutObjectRequest(bucket, key, in));
    }

    @Override
    public InputStream getObject(String key) throws Exception {
        OSSObject object = client.getObject(bucket, key);
        return object.getObjectContent();
    }

    @Override
    public void deleteObject(String key) throws Exception {
        client.deleteObject(bucket, key);
    }

    @Override
    public String getAccessUrl(String key, long expireSeconds) throws Exception {
        Date expiration = new Date(System.currentTimeMillis() + expireSeconds * 1000);
        URL url = client.generatePresignedUrl(bucket, key, expiration);
        return url.toString();
    }

    @Override
    public void putChunk(String chunkKey, InputStream in, long size) throws Exception {
        putObject(chunkKey, in, size, "application/octet-stream");
    }

    @Override
    public void mergeChunks(String targetKey, List<String> chunkKeys) throws Exception {
        // OSS 无服务端 compose，下载分片合并后重新上传
        File tmp = Files.createTempFile("oss-merge", ".tmp").toFile();
        try (OutputStream out = new FileOutputStream(tmp)) {
            for (String chunkKey : chunkKeys) {
                try (InputStream in = getObject(chunkKey)) {
                    in.transferTo(out);
                }
            }
        }
        try (InputStream in = new FileInputStream(tmp)) {
            client.putObject(new PutObjectRequest(bucket, targetKey, in));
        } finally {
            tmp.delete();
        }
        for (String chunkKey : chunkKeys) {
            deleteObject(chunkKey);
        }
    }
}
