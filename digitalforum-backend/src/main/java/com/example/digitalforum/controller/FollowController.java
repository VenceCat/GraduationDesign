package com.example.digitalforum.controller;

import com.example.digitalforum.entity.Notification;
import com.example.digitalforum.entity.UserFollow;
import com.example.digitalforum.repository.NotificationRepository;
import com.example.digitalforum.repository.UserFollowRepository;
import com.example.digitalforum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/follow")
public class FollowController {
    @Autowired private UserFollowRepository followRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private NotificationRepository notificationRepository;

    @PostMapping
    public ResponseEntity<?> follow(@RequestParam Long followerId, @RequestParam Long followingId) {
        if (followerId.equals(followingId)) return ResponseEntity.badRequest().body("Cannot follow yourself");
        if (followRepository.findByFollowerIdAndFollowingId(followerId, followingId).isEmpty()) {
            UserFollow f = new UserFollow();
            f.setFollowerId(followerId); f.setFollowingId(followingId);
            followRepository.save(f);
            userRepository.findById(followerId).ifPresent(actor -> {
                Notification n = new Notification();
                n.setUserId(followingId); n.setType("follow");
                n.setActorId(actor.getId()); n.setActorName(actor.getUsername()); n.setActorAvatar(actor.getAvatar());
                notificationRepository.save(n);
            });
        }
        return ResponseEntity.ok(Map.of("code", 200));
    }

    @DeleteMapping
    public ResponseEntity<?> unfollow(@RequestParam Long followerId, @RequestParam Long followingId) {
        followRepository.findByFollowerIdAndFollowingId(followerId, followingId).ifPresent(followRepository::delete);
        return ResponseEntity.ok(Map.of("code", 200));
    }

    @GetMapping("/check")
    public ResponseEntity<?> check(@RequestParam Long followerId, @RequestParam Long followingId) {
        return ResponseEntity.ok(Map.of("code", 200, "data",
            followRepository.findByFollowerIdAndFollowingId(followerId, followingId).isPresent()));
    }

    @GetMapping("/counts/{userId}")
    public ResponseEntity<?> counts(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("code", 200, "data", Map.of(
            "followers", followRepository.countByFollowingId(userId),
            "following", followRepository.countByFollowerId(userId)
        )));
    }

    @GetMapping("/followers/{userId}")
    public ResponseEntity<?> followers(@PathVariable Long userId) {
        List<Map<String, Object>> users = followRepository.findByFollowingId(userId).stream()
            .map(f -> userRepository.findById(f.getFollowerId()))
            .filter(Optional::isPresent).map(opt -> {
                var u = opt.get();
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", u.getId()); m.put("username", u.getUsername()); m.put("avatar", u.getAvatar());
                return m;
            }).collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("code", 200, "data", users));
    }

    @GetMapping("/following/{userId}")
    public ResponseEntity<?> following(@PathVariable Long userId) {
        List<Map<String, Object>> users = followRepository.findByFollowerId(userId).stream()
            .map(f -> userRepository.findById(f.getFollowingId()))
            .filter(Optional::isPresent).map(opt -> {
                var u = opt.get();
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", u.getId()); m.put("username", u.getUsername()); m.put("avatar", u.getAvatar());
                return m;
            }).collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("code", 200, "data", users));
    }
}
