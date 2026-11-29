package com.uiam.file.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件信息实体
 */
@Data
@Entity
@Table(name = "sys_file_info")
public class FileInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 原始文件名 */
    private String fileName;

    /** 存储对象 key */
    @Column(length = 500)
    private String objectKey;

    /** 存储类型：local / minio / aliyun */
    private String storageType;

    /** 内容类型 */
    private String contentType;

    /** 文件大小（字节） */
    private Long size;

    /** 文件 MD5（用于秒传） */
    @Column(length = 64)
    private String md5;

    /** 状态：1-正常 */
    private Integer status;

    private LocalDateTime createTime;
}
