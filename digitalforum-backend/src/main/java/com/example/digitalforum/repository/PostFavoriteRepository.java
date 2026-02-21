package com.example.digitalforum.repository;

import com.example.digitalforum.entity.PostFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PostFavoriteRepository extends JpaRepository<PostFavorite, Long> {
    boolean existsByPostIdAndUserId(Long postId, Long userId);

    void deleteByPostIdAndUserId(Long postId, Long userId);

    List<PostFavorite> findByUserId(Long userId);

    @Query("SELECT COUNT(pf) FROM PostFavorite pf JOIN Post p ON pf.postId = p.id WHERE p.authorId = :authorId")
    int countByAuthorId(@Param("authorId") Long authorId);
}