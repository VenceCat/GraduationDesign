package com.example.digitalforum.service;

import com.example.digitalforum.entity.Post;
import com.example.digitalforum.entity.PostFavorite;
import com.example.digitalforum.repository.PostFavoriteRepository;
import com.example.digitalforum.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FavoriteService {

    @Autowired
    private PostFavoriteRepository favoriteRepository;

    @Autowired
    private PostRepository postRepository;

    @Transactional
    public void addFavorite(Long postId, Long userId) {
        if (!favoriteRepository.existsByPostIdAndUserId(postId, userId)) {
            PostFavorite fav = new PostFavorite(postId, userId);
            favoriteRepository.save(fav);
        }
    }

    @Transactional
    public void removeFavorite(Long postId, Long userId) {
        if (favoriteRepository.existsByPostIdAndUserId(postId, userId)) {
            favoriteRepository.deleteByPostIdAndUserId(postId, userId);
        }
    }

    public boolean isFavorited(Long postId, Long userId) {
        return favoriteRepository.existsByPostIdAndUserId(postId, userId);
    }

    // 获取用户收藏列表（这个方法必须在类的大括号内部！）
    public List<Post> getUserFavorites(Long userId) {
        // 1. 获取该用户所有的收藏记录
        List<PostFavorite> favorites = favoriteRepository.findByUserId(userId);

        // 2. 提取所有 postId
        List<Long> postIds = favorites.stream()
                .map(PostFavorite::getPostId)
                .collect(Collectors.toList());

        // 3. 根据 postId 列表查询帖子详情
        if (postIds.isEmpty()) {
            return new ArrayList<>();
        }
        return postRepository.findAllById(postIds);
    }
}