package com.example.digitalforum.repository;

import com.example.digitalforum.entity.PostFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostFavoriteRepository extends JpaRepository<PostFavorite, Long> {
    boolean existsByPostIdAndUserId(Long postId, Long userId);

    void deleteByPostIdAndUserId(Long postId, Long userId);

    List<PostFavorite> findByUserId(Long userId);
}