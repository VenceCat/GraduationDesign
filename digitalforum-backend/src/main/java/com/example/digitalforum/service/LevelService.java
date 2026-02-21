package com.example.digitalforum.service;

import com.example.digitalforum.repository.PostFavoriteRepository;
import com.example.digitalforum.repository.PostLikeRepository;
import com.example.digitalforum.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class LevelService {
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private PostLikeRepository postLikeRepository;
    @Autowired
    private PostFavoriteRepository postFavoriteRepository;

    public Map<String, Object> getUserLevel(Long userId) {
        int postCount = postRepository.findByAuthorId(userId).size();
        int likesReceived = postLikeRepository.countByAuthorId(userId);
        int favoritesReceived = postFavoriteRepository.countByAuthorId(userId);
        int score = postCount * 10 + likesReceived * 2 + favoritesReceived * 3;

        String level;
        if (score >= 500) level = "资深大神";
        else if (score >= 200) level = "论坛达人";
        else if (score >= 50) level = "活跃用户";
        else level = "新手村民";

        Map<String, Object> result = new HashMap<>();
        result.put("score", score);
        result.put("level", level);
        return result;
    }
}
