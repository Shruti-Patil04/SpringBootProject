package com.employee.demo.controller;

import com.employee.demo.services.FileService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@RestController
@RequestMapping("/files")
public class FileController {

    private final FileService fileService;
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @Operation(summary="Upload file")
    @PostMapping(value="/upload", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,@RequestParam("createdBy") String createdBy){
        try {
            return ResponseEntity.ok(fileService.uploadFile(file,createdBy));
        } catch(Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @Operation(summary="Update file")
    @PostMapping(value="/update/{id}", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> updateFile(@PathVariable int id,@RequestParam("file") MultipartFile file,@RequestParam("modifiedBy") String modifiedBy){
        try {
            return ResponseEntity.ok(fileService.updateFile(id,file,modifiedBy));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @Operation(summary="Download file by id")
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable int id){
        File file = fileService.downloadFile(id);
        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"").body(resource);
    }
}