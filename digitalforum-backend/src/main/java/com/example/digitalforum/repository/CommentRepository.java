package com.example.digitalforum.repository;

import com.example.digitalforum.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostIdOrderByCreatedAtDesc(Long postId);

    List<Comment> findByPostIdAndParentIdIsNullOrderByCreatedAtDesc(Long postId);

    List<Comment> findByParentIdOrderByCreatedAtAsc(Long parentId);

    int countByPostId(Long postId);
    List<Comment> findTop200ByOrderByCreatedAtDesc();

    @Modifying
    @Query("UPDATE Comment c SET c.authorAvatar = :avatar WHERE c.authorId = :authorId")
    void updateAvatarByAuthorId(@Param("authorId") Long authorId, @Param("avatar") String avatar);
}