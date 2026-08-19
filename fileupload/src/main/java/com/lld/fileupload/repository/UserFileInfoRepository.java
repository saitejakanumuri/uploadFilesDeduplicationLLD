package com.lld.fileupload.repository;

import com.lld.fileupload.entity.UserFileInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserFileInfoRepository extends JpaRepository<UserFileInfo, Long> {
}
