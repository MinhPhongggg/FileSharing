package com.example.filesharing.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="workspaces")
public class Workspace {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String name;

    @Column(nullable=false)
    private Long ownerId;

    private Long quotaBytes;   
    private Long usedBytes = 0L;

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    // getters/setters ...
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String n){this.name=n;}
    public Long getOwnerId(){return ownerId;} public void setOwnerId(Long o){this.ownerId=o;}
    public Long getQuotaBytes(){return quotaBytes;} public void setQuotaBytes(Long q){this.quotaBytes=q;}
    public Long getUsedBytes(){return usedBytes;} public void setUsedBytes(Long u){this.usedBytes=u;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant t){this.createdAt=t;}
}
