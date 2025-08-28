package com.example.hrds.repository;

import com.example.hrds.domain.entity.FileStorage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FileStorageRepository extends JpaRepository<FileStorage, UUID> {

    Optional<FileStorage> findByPath(String path);

    Optional<FileStorage> findByChecksum(String checksum);
}
