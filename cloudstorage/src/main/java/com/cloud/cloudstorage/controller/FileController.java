package com.cloud.cloudstorage.controller;

import com.cloud.cloudstorage.model.FileMetaData;
import com.cloud.cloudstorage.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*")
public class FileController {

    @Autowired
    private FileService fileService;

    // Upload
    @PostMapping("/upload")
    public ResponseEntity<?> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") Long userId
    ) throws Exception {

        FileMetaData meta =
                fileService.uploadFile(file, userId);

        return ResponseEntity.ok(meta);
    }

    // List files
    @GetMapping("/list/{userId}")
    public List<FileMetaData> listFiles(
            @PathVariable Long userId
    ) {
        return fileService.getUserFiles(userId);
    }

    // Download
    @GetMapping("/download/{fileId}")
    public ResponseEntity<byte[]> download(
            @PathVariable Long fileId
    ) throws Exception {

        byte[] data =
                fileService.downloadFile(fileId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=file")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    // Share
    @PostMapping("/share/{fileId}")
    public ResponseEntity<?> share(
            @PathVariable Long fileId,
            @RequestParam String email
    ) {

        fileService.shareFile(fileId, email);

        return ResponseEntity.ok("Shared!");
    }

    // DELETE FILE
    @DeleteMapping("/delete/{fileId}")
    public ResponseEntity<?> deleteFile(
            @PathVariable Long fileId
    ) {

        try {

            fileService.deleteFile(fileId);

            return ResponseEntity.ok("File deleted successfully");

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Delete failed: " + e.getMessage());
        }
    }


    @GetMapping("/cloud-status")
    public Map<String,String> getCloudStatus(){

        Map<String,String> status = new HashMap<>();

        status.put("cloud1", fileService.checkCloudStatus("storage/cloud1"));
        status.put("cloud2", fileService.checkCloudStatus("storage/cloud2"));
        status.put("cloud3", fileService.checkCloudStatus("storage/cloud3"));

        return status;
    }
}