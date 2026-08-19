package com.lld.fileupload.dto;

import org.springframework.web.multipart.MultipartFile;

public record InputFileData(MultipartFile file, Long userId) {}