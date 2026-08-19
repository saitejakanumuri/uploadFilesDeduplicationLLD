package com.lld.fileupload.controller;

import com.lld.fileupload.dto.FileResponse;
import com.lld.fileupload.dto.InputFileData;
import com.lld.fileupload.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<FileResponse> uploadFile(@ModelAttribute InputFileData payload) {
        try {
            return fileStorageService.uploadFile(payload.file(), payload.userId());
        } catch (Exception e) {
            return new ResponseEntity<>(new FileResponse("Failed to upload file"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}