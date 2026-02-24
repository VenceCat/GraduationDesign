package com.example.digitalforum.controller;

import com.example.digitalforum.entity.DeviceRating;
import com.example.digitalforum.repository.DeviceRatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin(origins = "*")
public class RatingController {
    @Autowired private DeviceRatingRepository ratingRepository;

    @GetMapping("/device/{deviceId}")
    public Map<String, Object> getRating(@PathVariable Long deviceId,
                                         @RequestParam(required = false) Long userId) {
        Map<String, Object> result = new HashMap<>();
        Double avg = ratingRepository.getAverageScore(deviceId);
        Long count = ratingRepository.getCount(deviceId);
        result.put("code", 200);
        result.put("average", avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0);
        result.put("count", count);
        if (userId != null) {
            ratingRepository.findByDeviceIdAndUserId(deviceId, userId).ifPresent(r -> {
                result.put("userScore", r.getScore());
                result.put("userComment", r.getComment());
            });
        }
        List<Object[]> reviewRows = ratingRepository.findReviewsByDeviceId(deviceId);
        List<Map<String, Object>> reviews = new ArrayList<>();
        for (Object[] row : reviewRows) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("id", row[0]); r.put("score", row[1]); r.put("comment", row[2]);
            r.put("createdAt", row[3]); r.put("userId", row[4]);
            r.put("username", row[5]); r.put("avatar", row[6]);
            reviews.add(r);
        }
        result.put("reviews", reviews);
        return result;
    }

    @PostMapping
    public Map<String, Object> rate(@RequestBody Map<String, Object> body) {
        Long deviceId = Long.valueOf(body.get("deviceId").toString());
        Long userId = Long.valueOf(body.get("userId").toString());
        int score = Integer.parseInt(body.get("score").toString());

        String comment = body.containsKey("comment") ? (String) body.get("comment") : null;
        DeviceRating rating = ratingRepository.findByDeviceIdAndUserId(deviceId, userId)
                .orElse(new DeviceRating());
        rating.setDeviceId(deviceId);
        rating.setUserId(userId);
        rating.setScore(score);
        if (comment != null) rating.setComment(comment.isBlank() ? null : comment.trim());
        ratingRepository.save(rating);

        return Map.of("code", 200, "message", "评分成功");
    }

    @GetMapping("/top")
    public Map<String, Object> getTopRated(@RequestParam(required = false) String category) {
        List<Object[]> rows = category != null ? ratingRepository.findAllWithRatingsByCategory(category) : ratingRepository.findAllWithRatings();
        List<Map<String, Object>> data = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("deviceId", row[0]);
            item.put("name", row[1]);
            item.put("brand", row[2]);
            item.put("category", row[3]);
            item.put("modelKey", row[4]);
            double avg = row[5] != null ? Math.round(((Number) row[5]).doubleValue() * 10.0) / 10.0 : 0.0;
            long cnt = row[6] != null ? ((Number) row[6]).longValue() : 0L;
            item.put("avgScore", cnt > 0 ? avg : null);
            item.put("count", cnt);
            data.add(item);
        }
        return Map.of("code", 200, "data", data);
    }
}
