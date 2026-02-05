package com.example.digitalforum.service;

import com.example.digitalforum.entity.Post;
import com.example.digitalforum.entity.PostLike;
import com.example.digitalforum.repository.PostLikeRepository;
import com.example.digitalforum.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeService {

    @Autowired
    private PostLikeRepository likeRepository;

    @Autowired
    private PostRepository postRepository;

    @Transactional
    public void likePost(Long postId, Long userId) {
        // 1. 检查是否已经点赞
        if (!likeRepository.existsByPostIdAndUserId(postId, userId)) {
            // 2. 创建点赞记录
            PostLike like = new PostLike(postId, userId);
            likeRepository.save(like);

            // 3. 更新帖子点赞数 (+1)
            // 这里使用了你 Post.java 中的 getLikeCount 和 setLikeCount
            Post post = postRepository.findById(postId).orElse(null);
            if (post != null) {
                post.setLikeCount(post.getLikeCount() + 1);
                postRepository.save(post);
            }
        }
    }

    @Transactional
    public void unlikePost(Long postId, Long userId) {
        // 1. 检查是否存在点赞
        if (likeRepository.existsByPostIdAndUserId(postId, userId)) {
            // 2. 删除记录
            likeRepository.deleteByPostIdAndUserId(postId, userId);

            // 3. 更新帖子点赞数 (-1)
            Post post = postRepository.findById(postId).orElse(null);
            if (post != null && post.getLikeCount() > 0) {
                post.setLikeCount(post.getLikeCount() - 1);
                postRepository.save(post);
            }
        }
    }

    public boolean isLiked(Long postId, Long userId) {
        return likeRepository.existsByPostIdAndUserId(postId, userId);
    }
}