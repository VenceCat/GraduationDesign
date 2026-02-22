package com.example.digitalforum.controller;

import com.example.digitalforum.entity.*;
import com.example.digitalforum.repository.*;
import com.example.digitalforum.service.LevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired private AccessLogRepository accessLogRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private CommentRepository commentRepository;
    @Autowired private ReportRepository reportRepository;
    @Autowired private AnnouncementRepository announcementRepository;
    @Autowired private SubcategoryRepository subcategoryRepository;
    @Autowired private LevelService levelService;

    private boolean isAdmin(Long userId) {
        if (userId == null) return false;
        return userRepository.findById(userId).map(u -> "admin".equals(u.getUsername())).orElse(false);
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats(@RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        List<AccessLog> last7DaysLogs = accessLogRepository.findByIsPageViewTrueAndCreatedAtAfter(sevenDaysAgo);
        Map<String, Long> countByDate = last7DaysLogs.stream()
            .collect(Collectors.groupingBy(l -> l.getCreatedAt().toLocalDate().toString(), Collectors.counting()));
        List<Map<String, Object>> last7Days = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            String date = LocalDate.now().minusDays(i).toString();
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("date", date); entry.put("count", countByDate.getOrDefault(date, 0L));
            last7Days.add(entry);
        }
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalPosts", postRepository.count()); stats.put("totalUsers", userRepository.count());
        stats.put("todayVisits", accessLogRepository.countByIsPageViewTrueAndCreatedAtAfter(todayStart));
        stats.put("totalVisits", accessLogRepository.countByIsPageViewTrue());
        stats.put("last7Days", last7Days);
        return ResponseEntity.ok(Map.of("code", 200, "data", stats));
    }

    @GetMapping("/stats/detail")
    public ResponseEntity<?> getStatsDetail(@RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        List<Post> allPosts = postRepository.findAll();
        Map<String, Long> catDist = allPosts.stream()
            .collect(Collectors.groupingBy(p -> p.getCategoryName() != null ? p.getCategoryName() : "其他", Collectors.counting()));
        Map<Long, Long> postCountByUser = allPosts.stream().filter(p -> p.getAuthorId() != null)
            .collect(Collectors.groupingBy(Post::getAuthorId, Collectors.counting()));
        List<Map<String, Object>> top5Users = postCountByUser.entrySet().stream()
            .sorted(Map.Entry.<Long, Long>comparingByValue().reversed()).limit(5)
            .map(e -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("userId", e.getKey()); m.put("postCount", e.getValue());
                allPosts.stream().filter(p -> e.getKey().equals(p.getAuthorId())).findFirst()
                    .ifPresent(p -> m.put("authorName", p.getAuthorName()));
                return m;
            }).collect(Collectors.toList());
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("top10Posts", postRepository.findTop10ByOrderByViewCountDesc());
        detail.put("top5Users", top5Users);
        detail.put("categoryDistribution", catDist);
        return ResponseEntity.ok(Map.of("code", 200, "data", detail));
    }

    @GetMapping("/logs")
    public ResponseEntity<?> getLogs(@RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return ResponseEntity.ok(Map.of("code", 200, "data", accessLogRepository.findTop200ByOrderByCreatedAtDesc()));
    }

    @GetMapping("/anomalies")
    public ResponseEntity<?> getAnomalies(@RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        LocalDateTime oneMinuteAgo = LocalDateTime.now().minusMinutes(1);
        List<AccessLog> recent = accessLogRepository.findByCreatedAtAfter(oneMinuteAgo);
        List<Map<String, Object>> anomalies = new ArrayList<>();
        recent.stream().collect(Collectors.groupingBy(AccessLog::getIp, Collectors.counting()))
            .entrySet().stream().filter(e -> e.getValue() > 30)
            .forEach(e -> anomalies.add(Map.of("type", "HIGH_FREQ_IP", "desc", "1分钟内请求超过30次", "ip", e.getKey(), "count", e.getValue())));
        recent.stream().filter(l -> l.getPath() != null && l.getPath().matches("/api/posts/\\d+"))
            .collect(Collectors.groupingBy(l -> l.getIp() + "|" + l.getPath(), Collectors.counting()))
            .entrySet().stream().filter(e -> e.getValue() > 10).forEach(e -> {
                String[] p = e.getKey().split("\\|", 2);
                anomalies.add(Map.of("type", "HIGH_FREQ_POST", "desc", "高频请求同一帖子", "ip", p[0], "path", p[1], "count", e.getValue()));
            });
        recent.stream().filter(l -> "/api/register".equals(l.getPath()) && "POST".equals(l.getMethod()))
            .collect(Collectors.groupingBy(AccessLog::getIp, Collectors.counting()))
            .entrySet().stream().filter(e -> e.getValue() > 3)
            .forEach(e -> anomalies.add(Map.of("type", "MASS_REGISTER", "desc", "短时间大量注册", "ip", e.getKey(), "count", e.getValue())));
        int hour = LocalDateTime.now().getHour();
        if (hour < 6) {
            long count = accessLogRepository.countByCreatedAtAfter(LocalDateTime.now().minusMinutes(5));
            if (count > 50) anomalies.add(Map.of("type", "OFF_HOURS", "desc", "非工作时段异常流量", "hour", hour, "count", count));
        }
        return ResponseEntity.ok(Map.of("code", 200, "data", anomalies));
    }

    // ===== 用户管理 =====
    @GetMapping("/users")
    public ResponseEntity<?> getUsers(@RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        List<Post> allPosts = postRepository.findAll();
        Map<Long, Long> postCounts = allPosts.stream().filter(p -> p.getAuthorId() != null)
            .collect(Collectors.groupingBy(Post::getAuthorId, Collectors.counting()));
        List<Map<String, Object>> users = userRepository.findAll().stream().map(u -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId()); m.put("username", u.getUsername());
            m.put("email", u.getEmail()); m.put("avatar", u.getAvatar());
            m.put("createdAt", u.getCreatedAt()); m.put("banned", u.getBanned());
            m.put("postCount", postCounts.getOrDefault(u.getId(), 0L));
            m.put("level", levelService.getUserLevel(u.getId()).get("level"));
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("code", 200, "data", users));
    }

    @PutMapping("/users/{id}/ban")
    public ResponseEntity<?> banUser(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return userRepository.findById(id).map(u -> { u.setBanned(true); userRepository.save(u);
            return ResponseEntity.ok(Map.of("code", 200)); }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/users/{id}/unban")
    public ResponseEntity<?> unbanUser(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return userRepository.findById(id).map(u -> { u.setBanned(false); userRepository.save(u);
            return ResponseEntity.ok(Map.of("code", 200)); }).orElse(ResponseEntity.notFound().build());
    }

    // ===== 帖子管理 =====
    @GetMapping("/posts")
    public ResponseEntity<?> getAdminPosts(@RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return ResponseEntity.ok(Map.of("code", 200, "data", postRepository.findTop200ByOrderByCreatedAtDesc()));
    }

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        postRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("code", 200));
    }

    @PutMapping("/posts/{id}/pin")
    public ResponseEntity<?> pinPost(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return postRepository.findById(id).map(p -> {
            p.setPinned(!Boolean.TRUE.equals(p.getPinned())); postRepository.save(p);
            return ResponseEntity.ok(Map.of("code", 200, "pinned", p.getPinned()));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ===== 评论管理 =====
    @GetMapping("/comments")
    public ResponseEntity<?> getAdminComments(@RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return ResponseEntity.ok(Map.of("code", 200, "data", commentRepository.findTop200ByOrderByCreatedAtDesc()));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        commentRepository.findById(id).ifPresent(c ->
            postRepository.findById(c.getPostId()).ifPresent(p -> {
                p.setCommentCount(Math.max(0, p.getCommentCount() == null ? 0 : p.getCommentCount() - 1));
                postRepository.save(p);
            })
        );
        commentRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("code", 200));
    }

    // ===== 举报管理 =====
    @GetMapping("/reports")
    public ResponseEntity<?> getReports(@RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return ResponseEntity.ok(Map.of("code", 200, "data", reportRepository.findAllByOrderByCreatedAtDesc()));
    }

    @PutMapping("/reports/{id}/resolve")
    public ResponseEntity<?> resolveReport(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return reportRepository.findById(id).map(r -> { r.setStatus("RESOLVED"); reportRepository.save(r);
            return ResponseEntity.ok(Map.of("code", 200)); }).orElse(ResponseEntity.notFound().build());
    }

    // ===== 公告管理 =====
    @PostMapping("/announcements")
    public ResponseEntity<?> createAnnouncement(@RequestParam Long userId, @RequestBody Announcement body) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return ResponseEntity.ok(Map.of("code", 200, "data", announcementRepository.save(body)));
    }

    @DeleteMapping("/announcements/{id}")
    public ResponseEntity<?> deleteAnnouncement(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        announcementRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("code", 200));
    }

    @PatchMapping("/announcements/{id}/pin")
    public ResponseEntity<?> togglePin(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        Announcement a = announcementRepository.findById(id).orElseThrow();
        a.setIsPinned(!Boolean.TRUE.equals(a.getIsPinned()));
        return ResponseEntity.ok(Map.of("code", 200, "data", announcementRepository.save(a)));
    }

    // ===== 子分类管理 =====
    @GetMapping("/subcategories/{categoryId}")
    public ResponseEntity<?> getAdminSubcategories(@PathVariable String categoryId, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return ResponseEntity.ok(Map.of("code", 200, "data", subcategoryRepository.findByCategoryIdOrderByName(categoryId)));
    }

    @PostMapping("/subcategories")
    public ResponseEntity<?> createSubcategory(@RequestParam Long userId, @RequestBody com.example.digitalforum.entity.Subcategory body) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        return ResponseEntity.ok(Map.of("code", 200, "data", subcategoryRepository.save(body)));
    }

    @PutMapping("/subcategories/{id}")
    public ResponseEntity<?> updateSubcategory(@PathVariable Long id, @RequestParam Long userId, @RequestBody com.example.digitalforum.entity.Subcategory body) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        body.setId(id);
        return ResponseEntity.ok(Map.of("code", 200, "data", subcategoryRepository.save(body)));
    }

    @DeleteMapping("/subcategories/{id}")
    public ResponseEntity<?> deleteSubcategory(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        subcategoryRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("code", 200));
    }
}
