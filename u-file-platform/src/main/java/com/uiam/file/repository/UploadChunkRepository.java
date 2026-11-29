package com.uiam.file.repository;

import com.uiam.file.entity.UploadChunk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UploadChunkRepository extends JpaRepository<UploadChunk, Long> {

    List<UploadChunk> findByUploadIdOrderByChunkIndexAsc(String uploadId);

    void deleteByUploadId(String uploadId);
}
