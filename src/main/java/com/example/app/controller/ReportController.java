package com.example.app.controller;

import com.example.app.dto.ReportDTO;
import com.example.app.entity.Role;
import com.example.app.entity.User;
import com.example.app.service.ReportService;
import com.example.app.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin
public class ReportController {

    @Autowired
    private ReportService reportService;

    private void checkAdmin() {
        User currentUser = SecurityUtil.getCurrentUser();
        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException("Access denied. Admin role required.");
        }
    }

    @GetMapping("/users")
    public ResponseEntity<List<ReportDTO>> getUserReports(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        checkAdmin();
        return ResponseEntity.ok(reportService.generateUserReports(startDate, endDate));
    }

    @GetMapping("/users/completed")
    public ResponseEntity<List<ReportDTO>> getCompletedUserReports(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        checkAdmin();
        return ResponseEntity.ok(reportService.generateCompletedUserReports(startDate, endDate));
    }
}

