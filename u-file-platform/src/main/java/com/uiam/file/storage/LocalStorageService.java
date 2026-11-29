package com.uiam.file.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 本地磁盘存储实现。
 */
@Component
public class LocalStorageService implements StorageService {

    private final String basePath;

    public LocalStorageService(@Value("${file.storage.local.base-path:D:/data/file-platform/}") String basePath) {
        this.basePath = basePath.endsWith("/") || basePath.endsWith("\\") ? basePath : basePath + "/";
    }

    @Override
    public String getType() {
        return "local";
    }

    @Override
    public void putObject(String key, InputStream in, long size, String contentType) throws Exception {
        Path target = resolve(key);
        Files.createDirectories(target.getParent());
        try (OutputStream out = Files.newOutputStream(target)) {
            in.transferTo(out);
        }
    }

    @Override
    public InputStream getObject(String key) throws Exception {
        return Files.newInputStream(resolve(key));
    }

    @Override
    public void deleteObject(String key) throws Exception {
        Files.deleteIfExists(resolve(key));
    }

    @Override
    public String getAccessUrl(String key, long expireSeconds) {
        // 本地存储：通过内部预览接口访问
        return "/file/preview?key=" + key;
    }

    @Override
    public void putChunk(String chunkKey, InputStream in, long size) throws Exception {
        Path target = resolve(chunkKey);
        Files.createDirectories(target.getParent());
        try (OutputStream out = Files.newOutputStream(target)) {
            in.transferTo(out);
        }
    }

    @Override
    public void mergeChunks(String targetKey, List<String> chunkKeys) throws Exception {
        Path target = resolve(targetKey);
        Files.createDirectories(target.getParent());
        try (OutputStream out = Files.newOutputStream(target)) {
            for (String chunkKey : chunkKeys) {
                Path chunk = resolve(chunkKey);
                try (InputStream in = Files.newInputStream(chunk)) {
                    in.transferTo(out);
                }
                // 合并后删除分片
                Files.deleteIfExists(chunk);
            }
        }
    }

    private Path resolve(String key) {
        // 防止路径穿越
        String safe = key.replace("..", "").replace("\\", "/");
        while (safe.startsWith("/")) {
            safe = safe.substring(1);
        }
        return Paths.get(basePath, safe);
    }
}
