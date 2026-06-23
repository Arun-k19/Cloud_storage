package com.cloud.cloudstorage.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "file_metadata")
public class FileMetaData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private String originalName;
    private Long fileSize;
    private String cloud1Path;
    private String cloud2Path;
    private String cloud3Path;
    private Long uploadedBy;
    private String sharedWith;
}