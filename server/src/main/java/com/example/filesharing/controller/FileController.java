package com.example.filesharing.controller;

import com.example.filesharing.model.FileEntity;
import com.example.filesharing.repository.FileRepository;
import com.example.filesharing.repository.UserRepository;
import com.example.filesharing.service.FileStorageService;
import com.example.filesharing.service.WorkspaceService;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private final FileRepository repo;
    private final FileStorageService storage;
    private final UserRepository userRepo;        // <- bổ sung
    private final WorkspaceService wsService;

    public FileController(FileRepository repo,
                          FileStorageService storage,
                          UserRepository userRepo,
                          WorkspaceService wsService) {
        this.repo = repo;
        this.storage = storage;
        this.userRepo = userRepo;
        this.wsService = wsService;
    }

    @GetMapping("/ping")
    public String ping() { return "pong"; }

    // @GetMapping
    // public List<FileEntity> list() { return repo.findAll(); }

    // @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    // public FileEntity upload(@RequestPart("file") MultipartFile file) throws IOException {
    //     return storage.savet(file);
    // }

    @GetMapping
    public List<FileEntity> list(@AuthenticationPrincipal UserDetails me,
                                @RequestParam Long workspaceId) {
        var user = userRepo.findByEmail(me.getUsername()).orElseThrow();
        wsService.requireMember(workspaceId, user.getId());
        return repo.findAll().stream()
                .filter(f -> f.getWorkspaceId().equals(workspaceId))
                .toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileEntity upload(@AuthenticationPrincipal UserDetails me,
                            @RequestParam Long workspaceId,
                            @RequestPart("file") MultipartFile file) throws IOException {
        var user = userRepo.findByEmail(me.getUsername()).orElseThrow();
        if (!wsService.canEdit(workspaceId, user.getId())) throw new RuntimeException("No permission");
        return storage.saveToWorkspace(workspaceId, user.getId(), file);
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
