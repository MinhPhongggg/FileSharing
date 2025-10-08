package com.example.filesharing.model;

import jakarta.persistence.*;

@Entity @Table(name="workspace_members",
        uniqueConstraints = @UniqueConstraint(columnNames = {"workspace_id","user_id"}))
public class WorkspaceMember {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="workspace_id", nullable=false)
    private Long workspaceId;

    @Column(name="user_id", nullable=false)
    private Long userId;

    @Column(nullable=false)
    private String role = "VIEWER"; // VIEWER | EDITOR | OWNER

    // getters/setters...
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getWorkspaceId(){return workspaceId;} public void setWorkspaceId(Long w){this.workspaceId=w;}
    public Long getUserId(){return userId;} public void setUserId(Long u){this.userId=u;}
    public String getRole(){return role;} public void setRole(String r){this.role=r;}
}
