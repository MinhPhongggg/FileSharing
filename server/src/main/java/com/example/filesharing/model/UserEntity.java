package com.example.filesharing.model;


import jakarta.persistence.*;
import java.time.Instant;


@Entity @Table(name = "users")
public class UserEntity {
@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;


@Column(nullable=false, unique=true)
private String email;


@Column(nullable=false)
private String displayName;


@Column(nullable=false)
private String passwordHash;


@Column(nullable=false)
private Instant createdAt = Instant.now();


// getters/setters
public Long getId() {return id;} public void setId(Long id){this.id=id;}
public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
public String getDisplayName(){return displayName;} public void setDisplayName(String d){this.displayName=d;}
public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String p){this.passwordHash=p;}
public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant t){this.createdAt=t;}
}