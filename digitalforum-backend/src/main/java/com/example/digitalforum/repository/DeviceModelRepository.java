package com.example.digitalforum.repository;

import com.example.digitalforum.entity.DeviceModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DeviceModelRepository extends JpaRepository<DeviceModel, Long> {
    List<DeviceModel> findByCategoryAndBrand(String category, String brand);
    Optional<DeviceModel> findByCategoryAndBrandAndModelKey(String category, String brand, String modelKey);
    List<DeviceModel> findByCategory(String category);
}
