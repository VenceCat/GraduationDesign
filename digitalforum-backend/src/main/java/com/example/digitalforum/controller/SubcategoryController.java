package com.example.digitalforum.controller;

import com.example.digitalforum.repository.SubcategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SubcategoryController {
    @Autowired private SubcategoryRepository subcategoryRepository;

    @GetMapping("/subcategories/{categoryId}")
    public ResponseEntity<?> getSubcategories(@PathVariable String categoryId) {
        return ResponseEntity.ok(Map.of("code", 200, "data", subcategoryRepository.findByCategoryIdOrderByName(categoryId)));
    }
}
