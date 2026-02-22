package com.example.digitalforum.controller;

import com.example.digitalforum.entity.Comment;
import com.example.digitalforum.entity.Notification;
import com.example.digitalforum.repository.CommentRepository;
import com.example.digitalforum.repository.NotificationRepository;
import com.example.digitalforum.repository.PostRepository;
import com.example.digitalforum.repository.UserRepository;
import com.example.digitalforum.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CommentController {

    @Autowired private CommentService commentService;
    @Autowired private CommentRepository commentRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private UserRepository userRepository;

    @PostMapping("/comments")
    public Map<String, Object> createComment(@RequestBody Comment comment) {
        Map<String, Object> result = new HashMap<>();
        try {
            Comment saved = commentService.createComment(comment);
            if (comment.getParentId() == null) {
                postRepository.findById(comment.getPostId()).ifPresent(post -> {
                    if (post.getAuthorId() != null && !post.getAuthorId().equals(comment.getAuthorId())) {
                        Notification n = new Notification();
                        n.setUserId(post.getAuthorId()); n.setType("comment");
                        n.setActorId(comment.getAuthorId()); n.setActorName(comment.getAuthorName()); n.setActorAvatar(comment.getAuthorAvatar());
                        n.setTargetId(post.getId()); n.setTargetTitle(post.getTitle());
                        notificationRepository.save(n);
                    }
                });
            }
            if (comment.getParentId() != null) {
                commentRepository.findById(comment.getParentId()).ifPresent(parent -> {
                    if (!parent.getAuthorId().equals(comment.getAuthorId())) {
                        Notification r = new Notification();
                        r.setUserId(parent.getAuthorId()); r.setType("reply");
                        r.setActorId(comment.getAuthorId()); r.setActorName(comment.getAuthorName()); r.setActorAvatar(comment.getAuthorAvatar());
                        r.setTargetId(comment.getPostId());
                        String preview = parent.getContent();
                        r.setTargetTitle(preview.length() > 30 ? preview.substring(0, 30) + "…" : preview);
                        notificationRepository.save(r);
                    }
                });
            }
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