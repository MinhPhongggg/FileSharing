package com.example.filesharing.controller;

import com.example.filesharing.model.FileEntity;
import com.example.filesharing.repository.FileRepository;
import com.example.filesharing.service.FileStorageService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private final FileRepository repo;
    private final FileStorageService storage;

    public FileController(FileRepository repo, FileStorageService storage) {
        this.repo = repo; this.storage = storage;
    }

    @GetMapping("/ping")
    public String ping() { return "pong"; }

    @GetMapping
    public List<FileEntity> list() { return repo.findAll(); }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileEntity upload(@RequestPart("file") MultipartFile file) throws IOException {
        return storage.save(file);
    }

    @GetMapping("/{id}")
public ResponseEntity<Resource> download(@PathVariable Long id) throws IOException {
    FileEntity fe = repo.findById(id).orElseThrow();
    java.nio.file.Path path = storage.resolve(fe.getStoredName());
    Resource resource = new FileSystemResource(path);

    String ct = fe.getContentType();
    if (ct == null) ct = Files.probeContentType(path);

    MediaType mediaType = (ct == null)
            ? MediaType.APPLICATION_OCTET_STREAM
            : MediaType.parseMediaType(ct);

    return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + fe.getOriginalName() + "\"")
            .contentType(mediaType)
            .body(resource);
}


    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) throws IOException {
        FileEntity fe = repo.findById(id).orElseThrow();
        Files.deleteIfExists(storage.resolve(fe.getStoredName()));
        repo.delete(fe);
    }
}
