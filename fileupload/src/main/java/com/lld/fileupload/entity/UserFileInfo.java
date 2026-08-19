package com.lld.fileupload.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_file_info")
@Getter
@Setter
@NoArgsConstructor
public class UserFileInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originalFileName;

    private Long userId;

    @ManyToOne
    @JoinColumn(name = "file_metadata_id")
    private FileMetadata fileMetadata;

    public UserFileInfo(String originalFileName, Long userId, FileMetadata fileMetadata) {
        this.originalFileName = originalFileName;
        this.userId = userId;
        this.fileMetadata = fileMetadata;
    }
}
