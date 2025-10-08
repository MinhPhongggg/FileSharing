package com.example.filesharing.service;

import com.example.filesharing.model.FileEntity;
import com.example.filesharing.repository.FileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {
    private final FileRepository fileRepository;
    private final Path storageDir;

    public FileStorageService(FileRepository fileRepository,
                              @Value("${app.storage.path}") String storagePath) throws IOException {
        this.fileRepository = fileRepository;
        this.storageDir = Paths.get(storagePath).toAbsolutePath();
        Files.createDirectories(this.storageDir);
    }

    // public FileEntity save(MultipartFile file) throws IOException {
    //     String cleanName = StringUtils.cleanPath(file.getOriginalFilename());
    //     String stored = UUID.randomUUID() + "-" + cleanName;
    //     Path target = storageDir.resolve(stored);
    //     Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

    //     FileEntity fe = new FileEntity();
    //     fe.setOriginalName(cleanName);
    //     fe.setStoredName(stored);
    //     fe.setContentType(file.getContentType());
    //     fe.setSizeBytes(file.getSize());
    //     return fileRepository.save(fe);
    // }

    public FileEntity saveToWorkspace(Long workspaceId, Long uploaderId, MultipartFile file) throws IOException {
        String cleanName = StringUtils.cleanPath(file.getOriginalFilename());
        String stored = UUID.randomUUID() + "-" + cleanName;
        Path target = resolveWorkspaceDir(workspaceId).resolve(stored);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        FileEntity fe = new FileEntity();
        fe.setOriginalName(cleanName);
        fe.setStoredName(stored);
        fe.setContentType(file.getContentType());
        fe.setSizeBytes(file.getSize());
        fe.setWorkspaceId(workspaceId);
        fe.setUploaderId(uploaderId);
        return fileRepository.save(fe);
    }

    public Path resolve(String storedName) { 
        return storageDir.resolve(storedName); 
    }

    public Path resolveWorkspaceDir(Long workspaceId) throws IOException {
        Path dir = storageDir.resolve(String.valueOf(workspaceId));
        Files.createDirectories(dir);
        return dir;
    }
}
