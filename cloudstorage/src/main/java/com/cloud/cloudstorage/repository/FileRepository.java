package com.cloud.cloudstorage.repository;

import com.cloud.cloudstorage.model.FileMetaData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FileRepository
        extends JpaRepository<FileMetaData, Long> {
    List<FileMetaData> findByUploadedBy(Long userId);
}