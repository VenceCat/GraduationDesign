package com.example.digitalforum.repository;

import com.example.digitalforum.entity.DeviceSpec;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeviceSpecRepository extends JpaRepository<DeviceSpec, Long> {
    List<DeviceSpec> findByModelIdOrderBySortOrder(Long modelId);
    void deleteByModelId(Long modelId);
}
