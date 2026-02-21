package com.example.digitalforum.repository;

import com.example.digitalforum.entity.BrowseHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BrowseHistoryRepository extends JpaRepository<BrowseHistory, Long> {
    void deleteByUserIdAndPostId(Long userId, Long postId);

    @Query("SELECT b.postId FROM BrowseHistory b WHERE b.userId = :userId ORDER BY b.viewedAt DESC")
    List<Long> findPostIdsByUserId(@Param("userId") Long userId, Pageable pageable);
}
