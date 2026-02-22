package com.example.digitalforum.repository;

import com.example.digitalforum.entity.CommentLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CommentLikeRepository extends JpaRepository<CommentLike, Long> {
    boolean existsByCommentIdAndUserId(Long commentId, Long userId);
    void deleteByCommentIdAndUserId(Long commentId, Long userId);
    @Query("SELECT cl.commentId FROM CommentLike cl WHERE cl.userId = :userId")
    List<Long> findCommentIdsByUserId(@Param("userId") Long userId);
}
