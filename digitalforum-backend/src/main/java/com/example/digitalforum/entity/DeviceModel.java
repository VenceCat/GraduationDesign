package com.example.digitalforum.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "device_models")
public class DeviceModel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 50)
    private String category;
    @Column(length = 50)
    private String brand;
    @Column(name = "model_key", length = 100)
    private String modelKey;
    @Column(name = "model_name", length = 100)
    private String modelName;
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    public Long getId() { return id; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModelKey() { return modelKey; }
    public void setModelKey(String modelKey) { this.modelKey = modelKey; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
