package com.example.digitalforum.controller;

import com.example.digitalforum.entity.Report;
import com.example.digitalforum.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReportController {
    @Autowired private ReportRepository reportRepository;

    @PostMapping("/reports")
    public ResponseEntity<?> createReport(@RequestBody Report report) {
        reportRepository.save(report);
        return ResponseEntity.ok(Map.of("code", 200));
    }
}
