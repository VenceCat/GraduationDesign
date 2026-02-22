package com.example.digitalforum.controller;

import com.example.digitalforum.entity.Message;
import com.example.digitalforum.repository.MessageRepository;
import com.example.digitalforum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    @Autowired private MessageRepository messageRepository;
    @Autowired private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> send(@RequestBody Message msg) {
        msg.setIsRead(false);
        return ResponseEntity.ok(Map.of("code", 200, "data", messageRepository.save(msg)));
    }

    @GetMapping("/conversation")
    public ResponseEntity<?> conversation(@RequestParam Long userId, @RequestParam Long otherId) {
        List<Message> msgs = messageRepository.findConversation(userId, otherId);
        msgs.stream().filter(m -> m.getReceiverId().equals(userId) && !Boolean.TRUE.equals(m.getIsRead()))
            .forEach(m -> { m.setIsRead(true); messageRepository.save(m); });
        return ResponseEntity.ok(Map.of("code", 200, "data", msgs));
    }

    @GetMapping("/conversations/{userId}")
    public ResponseEntity<?> conversations(@PathVariable Long userId) {
        List<Message> all = messageRepository.findBySenderIdOrReceiverIdOrderByCreatedAtDesc(userId, userId);
        Set<Long> seen = new LinkedHashSet<>();
        all.forEach(m -> seen.add(m.getSenderId().equals(userId) ? m.getReceiverId() : m.getSenderId()));
        List<Map<String, Object>> result = seen.stream().map(pid -> {
            Map<String, Object> m = new LinkedHashMap<>();
            userRepository.findById(pid).ifPresent(u -> {
                m.put("userId", u.getId()); m.put("username", u.getUsername()); m.put("avatar", u.getAvatar());
            });
            List<Message> conv = messageRepository.findConversation(userId, pid);
            if (!conv.isEmpty()) {
                Message last = conv.get(conv.size() - 1);
                m.put("lastMessage", last.getContent());
                m.put("lastTime", last.getCreatedAt());
                m.put("unread", conv.stream().filter(msg ->
                    msg.getReceiverId().equals(userId) && !Boolean.TRUE.equals(msg.getIsRead())).count());
            }
            return m;
        }).filter(m -> m.containsKey("username")).collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("code", 200, "data", result));
    }

    @GetMapping("/unread/{userId}")
    public ResponseEntity<?> unread(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("code", 200, "data", messageRepository.countByReceiverIdAndIsReadFalse(userId)));
    }
}
