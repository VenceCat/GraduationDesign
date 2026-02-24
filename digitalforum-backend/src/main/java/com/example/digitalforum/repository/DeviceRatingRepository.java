package com.example.digitalforum.repository;

import com.example.digitalforum.entity.DeviceRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DeviceRatingRepository extends JpaRepository<DeviceRating, Long> {
    Optional<DeviceRating> findByDeviceIdAndUserId(Long deviceId, Long userId);

    @Query("SELECT AVG(r.score) FROM DeviceRating r WHERE r.deviceId = :deviceId")
    Double getAverageScore(@Param("deviceId") Long deviceId);

    @Query("SELECT COUNT(r) FROM DeviceRating r WHERE r.deviceId = :deviceId")
    Long getCount(@Param("deviceId") Long deviceId);

    @Query(value = "SELECT r.id, r.score, r.comment, r.created_at, r.user_id, u.username, u.avatar " +
            "FROM device_ratings r JOIN users u ON r.user_id = u.id " +
            "WHERE r.device_id = :deviceId AND r.comment IS NOT NULL AND r.comment != '' " +
            "ORDER BY r.created_at DESC", nativeQuery = true)
    List<Object[]> findReviewsByDeviceId(@Param("deviceId") Long deviceId);

    @Query(value = "SELECT dm.id, dm.model_name, dm.brand, dm.category, dm.model_key, AVG(r.score) as avg_score, COUNT(r.id) as cnt " +
            "FROM device_models dm LEFT JOIN device_ratings r ON dm.id = r.device_id " +
            "GROUP BY dm.id, dm.model_name, dm.brand, dm.category, dm.model_key " +
            "ORDER BY avg_score DESC, cnt DESC", nativeQuery = true)
    List<Object[]> findAllWithRatings();

    @Query(value = "SELECT dm.id, dm.model_name, dm.brand, dm.category, dm.model_key, AVG(r.score) as avg_score, COUNT(r.id) as cnt " +
            "FROM device_models dm LEFT JOIN device_ratings r ON dm.id = r.device_id " +
            "WHERE dm.category = :category " +
            "GROUP BY dm.id, dm.model_name, dm.brand, dm.category, dm.model_key " +
            "ORDER BY avg_score DESC, cnt DESC", nativeQuery = true)
    List<Object[]> findAllWithRatingsByCategory(@Param("category") String category);
}
