package com.lld.fileupload.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "file_metadata")
@Getter
@Setter
@NoArgsConstructor
public class FileMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String hash;

    private String fileUrl;

    private Long size;

    private Integer refCount = 1;

    public FileMetadata(String hash, String fileUrl, Long size) {
        this.hash = hash;
        this.fileUrl = fileUrl;
        this.size = size;
    }

    public void incrementRefCount() {
        this.refCount++;
    }
}