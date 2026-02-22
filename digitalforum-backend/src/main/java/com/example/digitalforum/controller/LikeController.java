package com.example.digitalforum.controller;

import com.example.digitalforum.dto.InteractionRequest;
import com.example.digitalforum.entity.CommentLike;
import com.example.digitalforum.entity.Notification;
import com.example.digitalforum.entity.User;
import com.example.digitalforum.repository.CommentLikeRepository;
import com.example.digitalforum.repository.CommentRepository;
import com.example.digitalforum.repository.NotificationRepository;
import com.example.digitalforum.repository.PostRepository;
import com.example.digitalforum.repository.UserRepository;
import com.example.digitalforum.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LikeController {

    @Autowired private LikeService likeService;
    @Autowired private CommentLikeRepository commentLikeRepository;
    @Autowired private CommentRepository commentRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private UserRepository userRepository;

    // 点赞
    @PostMapping("/likes")
    public Map<String, Object> likePost(@RequestBody InteractionRequest req) {
        Map<String, Object> result = new HashMap<>();
        try {
            likeService.likePost(req.getPostId(), req.getUserId());
            postRepository.findById(req.getPostId()).ifPresent(post -> {
                if (post.getAuthorId() != null && !post.getAuthorId().equals(req.getUserId())) {
                    userRepository.findById(req.getUserId()).ifPresent(actor -> {
                        Notification n = new Notification();
                        n.setUserId(post.getAuthorId()); n.setType("like");
                        n.setActorId(actor.getId()); n.setActorName(actor.getUsername()); n.setActorAvatar(actor.getAvatar());
                        n.setTargetId(post.getId()); n.setTargetTitle(post.getTitle());
                        notificationRepository.save(n);
                    });
                }
            });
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

    // 评论点赞
    @PostMapping("/comment-likes")
    public Map<String, Object> likeComment(@RequestBody Map<String, Long> req) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long commentId = req.get("commentId"), userId = req.get("userId");
            if (!commentLikeRepository.existsByCommentIdAndUserId(commentId, userId)) {
                commentLikeRepository.save(new CommentLike(commentId, userId));
                commentRepository.findById(commentId).ifPresent(c -> {
                    c.setLikeCount((c.getLikeCount() == null ? 0 : c.getLikeCount()) + 1);
                    commentRepository.save(c);
                });
            }
            result.put("code", 200);
        } catch (Exception e) { result.put("code", 400); }
        return result;
    }

    @DeleteMapping("/comment-likes")
    public Map<String, Object> unlikeComment(@RequestBody Map<String, Long> req) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long commentId = req.get("commentId"), userId = req.get("userId");
            commentLikeRepository.deleteByCommentIdAndUserId(commentId, userId);
            commentRepository.findById(commentId).ifPresent(c -> {
                c.setLikeCount(Math.max(0, (c.getLikeCount() == null ? 0 : c.getLikeCount()) - 1));
                commentRepository.save(c);
            });
            result.put("code", 200);
        } catch (Exception e) { result.put("code", 400); }
        return result;
    }

    @GetMapping("/comment-likes/user/{userId}")
    public Map<String, Object> getLikedComments(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", commentLikeRepository.findCommentIdsByUserId(userId));
        return result;
    }
}