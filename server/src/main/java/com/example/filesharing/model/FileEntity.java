package com.example.filesharing.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "files")
public class FileEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String originalName;

    @Column(nullable = false, unique = true)
    private String storedName;

    private String contentType;
    private Long sizeBytes;

    @Column(nullable = false)
    private Instant uploadedAt = Instant.now();

    @Column(nullable=false)
    private Long workspaceId;

    @Column(nullable=false)
    private Long uploaderId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getStoredName() { return storedName; }
    public void setStoredName(String storedName) { this.storedName = storedName; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public Long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(Long sizeBytes) { this.sizeBytes = sizeBytes; }
    public Instant getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(Instant uploadedAt) { this.uploadedAt = uploadedAt; }

    public Long getWorkspaceId(){return workspaceId;} 
    public void setWorkspaceId(Long w){this.workspaceId=w;}
    public Long getUploaderId(){return uploaderId;} 
    public void setUploaderId(Long u){this.uploaderId=u;}
}
