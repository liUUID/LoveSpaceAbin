package com.uiam.file.storage;

import java.io.InputStream;
import java.util.List;

/**
 * 存储抽象：本地 / MinIO / 阿里云OSS 统一接口。
 */
public interface StorageService {

    /** 存储类型标识：local / minio / aliyun */
    String getType();

    /** 上传单个对象 */
    void putObject(String key, InputStream in, long size, String contentType) throws Exception;

    /** 下载对象（返回输入流，调用方负责关闭） */
    InputStream getObject(String key) throws Exception;

    /** 删除对象 */
    void deleteObject(String key) throws Exception;

    /** 获取可访问的 URL（本地返回内部地址，MinIO/OSS 返回预签名 URL） */
    String getAccessUrl(String key, long expireSeconds) throws Exception;

    /** 上传分片（作为独立对象/文件存储） */
    void putChunk(String chunkKey, InputStream in, long size) throws Exception;

    /** 合并分片为目标对象 */
    void mergeChunks(String targetKey, List<String> chunkKeys) throws Exception;
}
