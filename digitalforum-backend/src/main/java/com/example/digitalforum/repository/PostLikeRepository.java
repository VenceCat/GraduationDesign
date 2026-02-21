package com.example.digitalforum.repository;

import com.example.digitalforum.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    boolean existsByPostIdAndUserId(Long postId, Long userId);

    void deleteByPostIdAndUserId(Long postId, Long userId);

    @Query("SELECT COUNT(pl) FROM PostLike pl JOIN Post p ON pl.postId = p.id WHERE p.authorId = :authorId")
    int countByAuthorId(@Param("authorId") Long authorId);
}