package com.example.flowmanager.repository;

import com.example.flowmanager.entity.FileTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FileTaskRepository extends JpaRepository<FileTask, UUID> {
}
