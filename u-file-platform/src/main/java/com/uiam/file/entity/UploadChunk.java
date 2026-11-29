package com.uiam.file.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分片上传记录（用于断点续传）
 */
@Data
@Entity
@Table(name = "sys_upload_chunk", indexes = {
        @Index(name = "idx_chunk_upload", columnList = "uploadId")
})
public class UploadChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 上传会话 ID（客户端生成，用于断点续传） */
    @Column(length = 64)
    private String uploadId;

    /** 分片索引（从 0 开始） */
    private Integer chunkIndex;

    /** 分片存储 key */
    @Column(length = 500)
    private String chunkKey;

    /** 分片大小 */
    private Long size;

    private LocalDateTime createTime;
}
