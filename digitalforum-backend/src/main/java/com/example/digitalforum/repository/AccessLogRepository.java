package com.example.digitalforum.repository;

import com.example.digitalforum.entity.AccessLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AccessLogRepository extends JpaRepository<AccessLog, Long> {
    List<AccessLog> findTop200ByOrderByCreatedAtDesc();
    long countByCreatedAtAfter(LocalDateTime time);
    List<AccessLog> findByCreatedAtAfter(LocalDateTime time);
    long countByIsPageViewTrueAndCreatedAtAfter(LocalDateTime time);
    long countByIsPageViewTrue();
    List<AccessLog> findByIsPageViewTrueAndCreatedAtAfter(LocalDateTime time);
}
