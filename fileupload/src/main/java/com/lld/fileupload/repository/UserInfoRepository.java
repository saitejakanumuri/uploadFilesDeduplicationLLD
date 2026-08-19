package com.lld.fileupload.repository;

import com.lld.fileupload.entity.UserFileInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserInfoRepository extends JpaRepository<UserFileInfo, Long> {

    @Query("SELECT u FROM UserFileInfo u WHERE u.userId = :userId")
    List<UserFileInfo> findByUserId(@Param("userId") Long userId);

    @Query("SELECT u FROM UserFileInfo u WHERE u.userId = :userId AND u.fileMetadata.id = :fileMetadataId")
    List<UserFileInfo> findByUserIdAndFileMetadataId(@Param("userId") Long userId, @Param("fileMetadataId") Long fileMetadataId);
}