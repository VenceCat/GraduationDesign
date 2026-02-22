package com.example.digitalforum.controller;

import com.example.digitalforum.entity.Notification;
import com.example.digitalforum.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired private NotificationRepository notificationRepository;

    @GetMapping("/{userId}")
    public ResponseEntity<?> list(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("code", 200, "data",
            notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)));
    }

    @GetMapping("/unread/{userId}")
    public ResponseEntity<?> unreadCount(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("code", 200, "data",
            notificationRepository.countByUserIdAndIsReadFalse(userId)));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<?> markRead(@PathVariable Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setIsRead(true);
            notificationRepository.save(n);
        });
        return ResponseEntity.ok(Map.of("code", 200));
    }

    @PatchMapping("/read-all/{userId}")
    public ResponseEntity<?> markAllRead(@PathVariable Long userId) {
        var list = notificationRepository.findByUserIdAndIsReadFalse(userId);
        list.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(list);
        return ResponseEntity.ok(Map.of("code", 200));
    }
}
