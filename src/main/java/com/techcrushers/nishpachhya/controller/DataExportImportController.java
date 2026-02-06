package com.techcrushers.nishpachhya.controller;

import com.techcrushers.nishpachhya.dto.ApiResponse;
import com.techcrushers.nishpachhya.service.DataExportImportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/data")
@RequiredArgsConstructor
@org.springframework.security.access.prepost.PreAuthorize("hasRole('SUPER_ADMIN')")
public class DataExportImportController {

    private final DataExportImportService dataExportImportService;

    // --- Student ---

    @GetMapping("/export/students")
    public void exportStudents(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"students.csv\"");
        dataExportImportService.exportStudents(response.getWriter());
    }

    @PostMapping("/import/students")
    public ResponseEntity<ApiResponse<Void>> importStudents(@RequestParam("file") MultipartFile file)
            throws IOException {
        dataExportImportService.importStudents(file.getInputStream());
        return ResponseEntity.ok(ApiResponse.success("Students imported successfully", null));
    }

    // --- University ---

    @GetMapping("/export/universities")
    public void exportUniversities(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"universities.csv\"");
        dataExportImportService.exportUniversities(response.getWriter());
    }

    @PostMapping("/import/universities")
    public ResponseEntity<ApiResponse<Void>> importUniversities(@RequestParam("file") MultipartFile file)
            throws IOException {
        dataExportImportService.importUniversities(file.getInputStream());
        return ResponseEntity.ok(ApiResponse.success("Universities imported successfully", null));
    }

    // --- Consultancy ---

    @GetMapping("/export/consultancies")
    public void exportConsultancies(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"consultancies.csv\"");
        dataExportImportService.exportConsultancies(response.getWriter());
    }

    @PostMapping("/import/consultancies")
    public ResponseEntity<ApiResponse<Void>> importConsultancies(@RequestParam("file") MultipartFile file)
            throws IOException {
        dataExportImportService.importConsultancies(file.getInputStream());
        return ResponseEntity.ok(ApiResponse.success("Consultancies imported successfully", null));
    }
}
