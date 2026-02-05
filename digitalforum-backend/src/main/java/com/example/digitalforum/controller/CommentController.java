package com.example.digitalforum.controller;

import com.example.digitalforum.entity.Comment;
import com.example.digitalforum.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/comments")
    public Map<String, Object> createComment(@RequestBody Comment comment) {
        Map<String, Object> result = new HashMap<>();
        try {
            Comment saved = commentService.createComment(comment);
            result.put("code", 200);
            result.put("message", "评论成功");
            result.put("data", saved);
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", "评论失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/comments/post/{postId}")
    public Map<String, Object> getCommentsByPost(@PathVariable Long postId) {
        Map<String, Object> result = new HashMap<>();
        List<Comment> comments = commentService.getCommentsByPostId(postId);
        result.put("code", 200);
        result.put("data", comments);
        return result;
    }

    @DeleteMapping("/comments/{id}")
    public Map<String, Object> deleteComment(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            commentService.deleteComment(id);
            result.put("code", 200);
            result.put("message", "删除成功");
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", "删除失败");
        }
        return result;
    }
}