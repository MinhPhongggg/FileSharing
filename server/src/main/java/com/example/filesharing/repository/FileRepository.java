package com.example.filesharing.repository;

import com.example.filesharing.model.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FileRepository extends JpaRepository<FileEntity, Long> {
    Optional<FileEntity> findByStoredName(String storedName);
}
