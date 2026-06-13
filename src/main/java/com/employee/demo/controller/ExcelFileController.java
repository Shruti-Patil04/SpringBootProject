package com.employee.demo.controller;

import com.employee.demo.services.ExcelFileService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/excel")
public class ExcelFileController {
    private final ExcelFileService excelFileService;
    public ExcelFileController(ExcelFileService excelFileService) {
        this.excelFileService = excelFileService;
    }

    // upload
    @PostMapping(value="/upload", consumes="multipart/form-data")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(excelFileService.uploadExcel(file));
    }
    //download
    @GetMapping("/download")
    public ResponseEntity<byte[]> download(@RequestParam int limit) {
        byte[] file = excelFileService.downloadExcel(limit);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=loan-data.xlsx").contentType(MediaType.APPLICATION_OCTET_STREAM).body(file);
    }
}