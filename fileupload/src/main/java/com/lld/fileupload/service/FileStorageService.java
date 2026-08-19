package com.lld.fileupload.service;

import com.lld.fileupload.dto.FileResponse;
import com.lld.fileupload.entity.FileMetadata;
import com.lld.fileupload.entity.UserFileInfo;
import com.lld.fileupload.repository.FileMetadataRepository;
import com.lld.fileupload.repository.UserFileInfoRepository;
import com.lld.fileupload.util.HashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import java.util.concurrent.TimeUnit;

import java.util.Optional;

@Service
public class FileStorageService {

    @Autowired
    private FileMetadataRepository fileMetadataRepository;

    @Autowired
    private UserFileInfoRepository userFileInfoRepository;

    @Autowired
    private RedissonClient redissionClient;

    public ResponseEntity<FileResponse> uploadFile(MultipartFile file, Long userId) throws Exception {
        // 1. Calculate hash
        String fileHash = HashUtil.calculateHash(file.getInputStream());
        RLock lock = redissionClient.getLock("file-lock:"+fileHash);
        try{

            if(lock.tryLock(10, 30, TimeUnit.SECONDS)){
                try{
                    Optional<FileMetadata> existingFile = fileMetadataRepository.findByHash(fileHash);

                    FileMetadata fileInfo;
                    if (existingFile.isPresent()) {
                        fileInfo = existingFile.get();
                        fileInfo.incrementRefCount();
                    } else {
                        String fileUrl = saveToS3(file, fileHash);
                        fileInfo = new FileMetadata(fileHash, fileUrl, file.getSize());
                    }
                    fileMetadataRepository.save(fileInfo);

                    UserFileInfo userFile = new UserFileInfo(file.getOriginalFilename(), userId, fileInfo);
                    userFileInfoRepository.save(userFile);

                    return new ResponseEntity<>(new FileResponse("file saved success!!"), HttpStatus.OK);
                } finally{
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ResponseEntity<>(new FileResponse("file not saved: interrupted"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(new FileResponse("file not saved: could not acquire lock"), HttpStatus.SERVICE_UNAVAILABLE);
    }

    public String saveToS3(MultipartFile file, String hash) {
        return "https://www.wearebuilders.com/xyz-abc-def.pdf";
    }
}