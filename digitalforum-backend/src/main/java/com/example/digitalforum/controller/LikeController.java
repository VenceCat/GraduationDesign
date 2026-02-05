package com.example.digitalforum.controller;

import com.example.digitalforum.dto.InteractionRequest;
import com.example.digitalforum.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LikeController {

    @Autowired
    private LikeService likeService;

    // 点赞
    @PostMapping("/likes")
    public Map<String, Object> likePost(@RequestBody InteractionRequest req) {
        Map<String, Object> result = new HashMap<>();
        try {
            likeService.likePost(req.getPostId(), req.getUserId());
            result.put("code", 200);
            result.put("message", "点赞成功");
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", "点赞失败");
        }
        return result;
    }

    // 取消点赞
    @DeleteMapping("/likes")
    public Map<String, Object> unlikePost(@RequestBody InteractionRequest req) {
        Map<String, Object> result = new HashMap<>();
        try {
            likeService.unlikePost(req.getPostId(), req.getUserId());
            result.put("code", 200);
            result.put("message", "取消成功");
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", "操作失败");
        }
        return result;
    }

    // 检查是否点赞
    @GetMapping("/likes/check/{postId}/{userId}")
    public Map<String, Object> checkLiked(@PathVariable Long postId, @PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", likeService.isLiked(postId, userId));
        return result;
    }
}