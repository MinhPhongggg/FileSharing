package com.example.filesharing.repository;
import com.example.filesharing.model.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;
public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {}