package com.uiam.file.storage;

import io.minio.*;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * MinIO 存储实现。
 */
@Component
@ConditionalOnProperty(name = "file.storage.type", havingValue = "minio")
public class MinioStorageService implements StorageService {

    private final MinioClient client;
    private final String bucket;

    public MinioStorageService(@Value("${file.storage.minio.endpoint}") String endpoint,
                               @Value("${file.storage.minio.access-key}") String accessKey,
                               @Value("${file.storage.minio.secret-key}") String secretKey,
                               @Value("${file.storage.minio.bucket}") String bucket) {
        this.client = MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
        this.bucket = bucket;
        ensureBucket();
    }

    private void ensureBucket() {
        try {
            boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
        } catch (Exception e) {
            throw new IllegalStateException("初始化 MinIO Bucket 失败", e);
        }
    }

    @Override
    public String getType() {
        return "minio";
    }

    @Override
    public void putObject(String key, InputStream in, long size, String contentType) throws Exception {
        client.putObject(PutObjectArgs.builder()
                .bucket(bucket).object(key)
                .stream(in, size, -1).contentType(contentType == null ? "application/octet-stream" : contentType)
                .build());
    }

    @Override
    public InputStream getObject(String key) throws Exception {
        return client.getObject(GetObjectArgs.builder().bucket(bucket).object(key).build());
    }

    @Override
    public void deleteObject(String key) throws Exception {
        client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(key).build());
    }

    @Override
    public String getAccessUrl(String key, long expireSeconds) throws Exception {
        return client.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .method(Method.GET).bucket(bucket).object(key)
                .expiry((int) expireSeconds, TimeUnit.SECONDS).build());
    }

    @Override
    public void putChunk(String chunkKey, InputStream in, long size) throws Exception {
        putObject(chunkKey, in, size, "application/octet-stream");
    }

    @Override
    public void mergeChunks(String targetKey, List<String> chunkKeys) throws Exception {
        // MinIO 服务端 compose，避免下载再上传
        List<ComposeSource> sources = chunkKeys.stream()
                .map(k -> ComposeSource.builder().bucket(bucket).object(k).build())
                .collect(Collectors.toList());
        client.composeObject(ComposeObjectArgs.builder()
                .bucket(bucket).object(targetKey).sources(sources).build());
        // 删除分片
        for (String chunkKey : chunkKeys) {
            deleteObject(chunkKey);
        }
    }
}
