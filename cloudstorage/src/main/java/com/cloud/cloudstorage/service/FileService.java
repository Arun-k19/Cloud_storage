package com.cloud.cloudstorage.service;

import com.cloud.cloudstorage.model.FileMetaData;
import com.cloud.cloudstorage.repository.FileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.List;

@Service
public class FileService {

    @Autowired
    private FileRepository fileRepository;

    @Autowired
    private EncryptionService encryptionService;

    @Value("${cloud.path.one}")
    private String cloud1;

    @Value("${cloud.path.two}")
    private String cloud2;

    @Value("${cloud.path.three}")
    private String cloud3;

    public FileMetaData uploadFile(
            MultipartFile file, Long userId
    ) throws Exception {

        // Encrypt பண்ணு
        byte[] encrypted = encryptionService
                .encrypt(file.getBytes());

        // Unique file name
        String fileName = System
                .currentTimeMillis()
                + "_" + file.getOriginalFilename();

        // 3 Clouds-ல Save பண்ணு
        Path p1 = Paths.get(cloud1, fileName);
        Path p2 = Paths.get(cloud2, fileName);
        Path p3 = Paths.get(cloud3, fileName);

        Files.createDirectories(
                Paths.get(cloud1));
        Files.createDirectories(
                Paths.get(cloud2));
        Files.createDirectories(
                Paths.get(cloud3));

        Files.write(p1, encrypted);
        Files.write(p2, encrypted);
        Files.write(p3, encrypted);

        // Metadata Save பண்ணு
        FileMetaData meta = new FileMetaData();
        meta.setFileName(fileName);
        meta.setOriginalName(
                file.getOriginalFilename());
        meta.setFileSize(file.getSize());
        meta.setCloud1Path(p1.toString());
        meta.setCloud2Path(p2.toString());
        meta.setCloud3Path(p3.toString());
        meta.setUploadedBy(userId);

        return fileRepository.save(meta);
    }

    public byte[] downloadFile(Long fileId) throws Exception {

        FileMetaData meta = fileRepository
                .findById(fileId)
                .orElseThrow(() ->
                        new RuntimeException("File not found!"));

        Path p1 = Paths.get(meta.getCloud1Path());
        Path p2 = Paths.get(meta.getCloud2Path());
        Path p3 = Paths.get(meta.getCloud3Path());

        byte[] encrypted = null;

        // Cloud1 check
        if (Files.exists(p1)) {
            encrypted = Files.readAllBytes(p1);
            System.out.println("Downloaded from Cloud1");
        }

        // Cloud2 check
        else if (Files.exists(p2)) {
            encrypted = Files.readAllBytes(p2);
            System.out.println("Downloaded from Cloud2");
        }

        // Cloud3 check
        else if (Files.exists(p3)) {
            encrypted = Files.readAllBytes(p3);
            System.out.println("Downloaded from Cloud3");
        }

        else {
            throw new RuntimeException("File not found in any cloud!");
        }

        return encryptionService.decrypt(encrypted);
    }

    public List<FileMetaData> getUserFiles(
            Long userId
    ) {
        return fileRepository
                .findByUploadedBy(userId);
    }

    public void shareFile(
            Long fileId, String email
    ) {
        FileMetaData meta = fileRepository
                .findById(fileId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "File not found!"));
        meta.setSharedWith(email);
        fileRepository.save(meta);
    }


    public void deleteFile(Long fileId) {

        FileMetaData meta = fileRepository
                .findById(fileId)
                .orElseThrow(() ->
                        new RuntimeException("File not found!"));

        try {

            Files.deleteIfExists(Paths.get(meta.getCloud1Path()));
            Files.deleteIfExists(Paths.get(meta.getCloud2Path()));
            Files.deleteIfExists(Paths.get(meta.getCloud3Path()));

            System.out.println("File deleted from all clouds");

        } catch (Exception e) {

            System.out.println("Error deleting file: " + e.getMessage());
        }

        fileRepository.deleteById(fileId);

        System.out.println("File deleted from DB");
    }


    public String checkCloudStatus(String path){

        Path p = Paths.get(path);

        if(Files.exists(p)){
            return "Active";
        }

        return "Down";
    }
}