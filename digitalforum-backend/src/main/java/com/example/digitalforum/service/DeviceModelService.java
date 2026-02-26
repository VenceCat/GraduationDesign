package com.example.digitalforum.service;

import com.example.digitalforum.entity.DeviceModel;
import com.example.digitalforum.entity.DeviceSpec;
import com.example.digitalforum.repository.DeviceModelRepository;
import com.example.digitalforum.repository.DeviceSpecRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DeviceModelService {

    @Autowired private DeviceModelRepository deviceModelRepository;
    @Autowired private DeviceSpecRepository deviceSpecRepository;

    public List<Map<String, Object>> getModelsByCategory(String category) {
        return deviceModelRepository.findByCategory(category).stream().map(m -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", m.getId());
            map.put("key", m.getModelKey());
            map.put("name", m.getModelName());
            map.put("imageUrl", m.getImageUrl() != null ? m.getImageUrl() : "");
            return map;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getModels(String category, String brand) {
        return deviceModelRepository.findByCategoryAndBrand(category, brand).stream().map(m -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", m.getId());
            map.put("key", m.getModelKey());
            map.put("name", m.getModelName());
            map.put("imageUrl", m.getImageUrl());
            return map;
        }).collect(Collectors.toList());
    }

    public Map<String, Object> getModelByKey(String category, String brand, String key) {
        return deviceModelRepository.findByCategoryAndBrandAndModelKey(category, brand, key).map(m -> {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("id", m.getId());
            result.put("key", m.getModelKey());
            result.put("name", m.getModelName());
            result.put("imageUrl", m.getImageUrl());
            List<Map<String, String>> specsList = new ArrayList<>();
            deviceSpecRepository.findByModelIdOrderBySortOrder(m.getId()).forEach(s -> {
                Map<String, String> entry = new LinkedHashMap<>();
                entry.put("key", s.getSpecKey());
                entry.put("value", s.getSpecValue());
                specsList.add(entry);
            });
            result.put("specs", specsList);
            return result;
        }).orElse(null);
    }

    @Transactional
    public DeviceModel createModel(DeviceModel model, List<DeviceSpec> specs) {
        DeviceModel saved = deviceModelRepository.save(model);
        if (specs != null) {
            specs.forEach(s -> s.setModelId(saved.getId()));
            deviceSpecRepository.saveAll(specs);
        }
        return saved;
    }

    @Transactional
    public DeviceModel updateModel(Long id, DeviceModel model, List<DeviceSpec> specs) {
        DeviceModel existing = deviceModelRepository.findById(id).orElseThrow();
        existing.setCategory(model.getCategory());
        existing.setBrand(model.getBrand());
        existing.setModelKey(model.getModelKey());
        existing.setModelName(model.getModelName());
        existing.setImageUrl(model.getImageUrl());
        deviceModelRepository.save(existing);
        deviceSpecRepository.deleteByModelId(id);
        if (specs != null) {
            specs.forEach(s -> s.setModelId(id));
            deviceSpecRepository.saveAll(specs);
        }
        return existing;
    }

    @Transactional
    public void deleteModel(Long id) {
        deviceSpecRepository.deleteByModelId(id);
        deviceModelRepository.deleteById(id);
    }

    public Map<String, Object> getModelById(Long id) {
        return deviceModelRepository.findById(id).map(m -> {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("id", m.getId());
            result.put("key", m.getModelKey());
            result.put("name", m.getModelName());
            result.put("category", m.getCategory());
            result.put("brand", m.getBrand());
            result.put("imageUrl", m.getImageUrl());
            List<Map<String, String>> specsList = new ArrayList<>();
            deviceSpecRepository.findByModelIdOrderBySortOrder(m.getId()).forEach(s -> {
                Map<String, String> entry = new LinkedHashMap<>();
                entry.put("key", s.getSpecKey());
                entry.put("value", s.getSpecValue());
                specsList.add(entry);
            });
            result.put("specs", specsList);
            return result;
        }).orElse(null);
    }
}
