package com.techcrushers.nishpachhya.controller;

import com.techcrushers.nishpachhya.dto.ApiResponse;
import com.techcrushers.nishpachhya.dto.UserDto;
import com.techcrushers.nishpachhya.enums.FileType;
import com.techcrushers.nishpachhya.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final StorageService storageService;
    private final com.techcrushers.nishpachhya.service.UserService userService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "OTHER") FileType type) {

        if (type == FileType.OTHER) {
            String url = storageService.uploadFile(file, type);
            return ResponseEntity.ok(ApiResponse.success("File uploaded successfully", Map.of("url", url)));
        }

        UserDto userDto = userService.uploadUserDocument(file, type);
        return ResponseEntity.ok(ApiResponse.success("File uploaded and linked to profile successfully", userDto));
    }
}
