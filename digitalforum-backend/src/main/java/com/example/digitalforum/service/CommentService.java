package com.example.digitalforum.service;

import com.example.digitalforum.entity.Comment;
import com.example.digitalforum.entity.Post;
import com.example.digitalforum.repository.CommentRepository;
import com.example.digitalforum.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    public Comment createComment(Comment comment) {
        Comment saved = commentRepository.save(comment);

        // 更新帖子评论数
        Post post = postRepository.findById(comment.getPostId()).orElse(null);
        if (post != null) {
            post.setCommentCount(post.getCommentCount() + 1);
            postRepository.save(post);
        }

        return saved;
    }

    public List<Comment> getCommentsByPostId(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId);
    }

    public int getCommentCount(Long postId) {
        return commentRepository.countByPostId(postId);
    }

    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}