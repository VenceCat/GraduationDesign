package com.example.digitalforum.controller;

import com.example.digitalforum.dto.InteractionRequest;
import com.example.digitalforum.entity.Post; // 引入 Post 实体
import com.example.digitalforum.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // 允许跨域
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    // 1. 收藏
    @PostMapping("/favorites")
    public Map<String, Object> favoritePost(@RequestBody InteractionRequest req) {
        Map<String, Object> result = new HashMap<>();
        try {
            favoriteService.addFavorite(req.getPostId(), req.getUserId());
            result.put("code", 200);
            result.put("message", "收藏成功");
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", "收藏失败");
        }
        return result;
    }

    // 2. 取消收藏
    @DeleteMapping("/favorites")
    public Map<String, Object> unfavoritePost(@RequestBody InteractionRequest req) {
        Map<String, Object> result = new HashMap<>();
        try {
            favoriteService.removeFavorite(req.getPostId(), req.getUserId());
            result.put("code", 200);
            result.put("message", "取消成功");
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", "操作失败");
        }
        return result;
    }

    // 3. 检查是否收藏
    @GetMapping("/favorites/check/{postId}/{userId}")
    public Map<String, Object> checkFavorited(@PathVariable Long postId, @PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        boolean isFavorited = favoriteService.isFavorited(postId, userId);
        result.put("code", 200);
        result.put("data", isFavorited);
        return result;
    }

    // 4. 获取用户的收藏列表 (这是你缺失的关键接口！)
    @GetMapping("/favorites/user/{userId}")
    public Map<String, Object> getUserFavorites(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 调用 Service 获取帖子列表
            List<Post> posts = favoriteService.getUserFavorites(userId);
            result.put("code", 200);
            result.put("data", posts);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取收藏列表失败: " + e.getMessage());
            e.printStackTrace(); // 在控制台打印错误详情
        }
        return result;
    }
}