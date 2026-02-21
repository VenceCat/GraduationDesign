package com.example.digitalforum.repository;

import com.example.digitalforum.entity.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {
    List<Subcategory> findByCategoryIdOrderByName(String categoryId);
}
