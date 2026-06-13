package com.employee.demo.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@Service
@Slf4j
public class FileService {
    private final JdbcTemplate jdbcTemplate;
    private final String uploadDir;
    public FileService(JdbcTemplate jdbcTemplate, @Value("${file.upload-dir}") String uploadDir) {
        this.jdbcTemplate = jdbcTemplate;
        this.uploadDir = uploadDir;
    }

    public String uploadFile(MultipartFile file, String createdBy)  {
        try {
            log.info("File upload started for user:{}", createdBy);

            Path path = Paths.get(uploadDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("Upload directory created:{}", path);
            }

            String fileName = file.getOriginalFilename();
            Path filePath = path.resolve(fileName);
            log.info("Saving File to Path:{}", filePath);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            LocalDateTime now = LocalDateTime.now();

            String sql = "INSERT INTO file (file_name, file_path, created_by, create_date, modified_by, modified_date) VALUES (?, ?, ?, ?, NULL, NULL) ";
            jdbcTemplate.update(sql, fileName, filePath.toString(), createdBy, Timestamp.valueOf(now));
            log.info("File Saved Successfully");
            return "File uploaded successfully";
        }catch(IOException e){
            log.error("File Upload Failed due to IO error",e);
            throw new RuntimeException("File Upload Failed");
        }catch(DataAccessException e){
            log.error("Database error during file upload",e);
            throw new RuntimeException("Database error");
        }catch(Exception e){
            log.error("Unexpected Error in uploadfilr",e);
            throw new RuntimeException("Unexpected error");
        }
    }

    public String updateFile(int id, MultipartFile file, String modifiedBy) throws IOException {
        try {
            log.info("updating file for user {}", id);
            Path path = Paths.get(uploadDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            String fileName = file.getOriginalFilename();
            Path filePath = path.resolve(fileName);

            log.info("Updating file to path: {}", filePath);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            LocalDateTime now = LocalDateTime.now();

            String sql = "UPDATE file SET file_name = ?, file_path = ?, modified_by = ?, modified_date = ? WHERE id = ?";
            jdbcTemplate.update(sql, fileName, filePath.toString(), modifiedBy, Timestamp.valueOf(now), id);
            log.info("File updated is Successfull");
            return "File updated successfully";
        } catch(IOException e) {
            log.error("File update failed (IO error)",e);
            throw new RuntimeException("File update failed");
        } catch(DataAccessException e) {
            log.error("Database error during update",e);
            throw new RuntimeException("Database error");
        } catch(Exception e) {
            log.error("Unexpected error in updateFile",e);
            throw new RuntimeException("Unexpected error");
        }
    }


    public java.io.File downloadFile(int id) {
        try {
            log.info("Download Request Received for id {}", id);
            String sql = "SELECT file_path FROM file WHERE id = ?";
            String filePath = jdbcTemplate.queryForObject(sql, String.class, id);
            log.info("File Fetched successfully from : {}", filePath);
            return new java.io.File(filePath);
        }catch(DataAccessException e) {
            log.error("Database error during download",e);
            throw new RuntimeException("File not found in DB");
        }catch(Exception e) {
            log.error("Unexpected error in downloadFile",e);
            throw new RuntimeException("Download failed");
        }
    }
}