package com.techcrushers.nishpachhya.service;

import com.techcrushers.nishpachhya.enums.FileType;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    /**
     * Uploads a file and returns the accessible URL or key.
     */
    String uploadFile(MultipartFile file, FileType fileType);

    /**
     * Deletes a file by its URL or key.
     */
    void deleteFile(String fileUrl);
}
