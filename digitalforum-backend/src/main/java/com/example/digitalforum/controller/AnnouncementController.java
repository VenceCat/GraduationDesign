package com.example.digitalforum.controller;

import com.example.digitalforum.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AnnouncementController {
    @Autowired private AnnouncementRepository announcementRepository;

    @GetMapping("/announcements")
    public ResponseEntity<?> getAnnouncements() {
        return ResponseEntity.ok(Map.of("code", 200, "data", announcementRepository.findAllByOrderByIsPinnedDescCreatedAtDesc()));
    }
}
