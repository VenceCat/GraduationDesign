package com.example.digitalforum.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "subcategories")
public class Subcategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "category_id", length = 50) private String categoryId;
    @Column(name = "sub_key", length = 50) private String subKey;
    @Column(length = 100) private String name;
    @Column(name = "image_url", length = 500) private String imageUrl;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public String getSubKey() { return subKey; }
    public void setSubKey(String subKey) { this.subKey = subKey; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
