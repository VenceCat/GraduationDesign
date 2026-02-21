package com.example.digitalforum.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "device_specs")
public class DeviceSpec {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "model_id")
    private Long modelId;
    @Column(name = "spec_key", length = 50)
    private String specKey;
    @Column(name = "spec_value", length = 200)
    private String specValue;
    @Column(name = "sort_order")
    private Integer sortOrder;

    public Long getId() { return id; }
    public Long getModelId() { return modelId; }
    public void setModelId(Long modelId) { this.modelId = modelId; }
    public String getSpecKey() { return specKey; }
    public void setSpecKey(String specKey) { this.specKey = specKey; }
    public String getSpecValue() { return specValue; }
    public void setSpecValue(String specValue) { this.specValue = specValue; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
