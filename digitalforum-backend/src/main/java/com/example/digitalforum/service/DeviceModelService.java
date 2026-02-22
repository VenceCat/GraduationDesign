package com.example.digitalforum.service;

import com.example.digitalforum.entity.DeviceModel;
import com.example.digitalforum.entity.DeviceSpec;
import com.example.digitalforum.repository.DeviceModelRepository;
import com.example.digitalforum.repository.DeviceSpecRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DeviceModelService {

    @Autowired private DeviceModelRepository deviceModelRepository;
    @Autowired private DeviceSpecRepository deviceSpecRepository;

    @PostConstruct
    public void seedIfEmpty() {
        if (deviceModelRepository.count() > 0) return;
        // phone - iphone
        seed("phone","iphone","iphone-16-pro","iPhone 16 Pro","处理器","A18 Pro","屏幕","6.3英寸 OLED","内存","8GB","存储","128GB起","相机","4800万像素");
        seed("phone","iphone","iphone-15-pro","iPhone 15 Pro","处理器","A17 Pro","屏幕","6.1英寸 OLED","内存","8GB","存储","128GB起","相机","4800万像素");
        seed("phone","iphone","iphone-14","iPhone 14","处理器","A15 Bionic","屏幕","6.1英寸 OLED","内存","6GB","存储","128GB起","相机","1200万像素");
        // phone - xiaomi
        seed("phone","xiaomi","xiaomi-15","小米15","处理器","骁龙8 Gen4","屏幕","6.36英寸 OLED","内存","12GB起","存储","256GB起","相机","5000万像素");
        seed("phone","xiaomi","xiaomi-14-pro","小米14 Pro","处理器","骁龙8 Gen3","屏幕","6.73英寸 OLED","内存","12GB起","存储","256GB起","相机","5000万像素");
        // phone - huawei
        seed("phone","huawei","mate-60-pro","Mate 60 Pro","处理器","麒麟9000S","屏幕","6.82英寸 OLED","内存","12GB","存储","256GB起","相机","5000万像素");
        seed("phone","huawei","p60-pro","P60 Pro","处理器","骁龙8+ Gen1","屏幕","6.67英寸 OLED","内存","8GB起","存储","256GB起","相机","4800万像素");
        // phone - samsung
        seed("phone","samsung","galaxy-s24-ultra","Galaxy S24 Ultra","处理器","骁龙8 Gen3","屏幕","6.8英寸 AMOLED","内存","12GB","存储","256GB起","相机","2亿像素");
        seed("phone","samsung","galaxy-s24","Galaxy S24","处理器","骁龙8 Gen3","屏幕","6.2英寸 AMOLED","内存","8GB","存储","128GB起","相机","5000万像素");
        // phone - oppo
        seed("phone","oppo","find-x7-pro","Find X7 Pro","处理器","天玑9300","屏幕","6.82英寸 OLED","内存","12GB起","存储","256GB起","相机","5000万像素");
        seed("phone","oppo","reno-11-pro","Reno11 Pro","处理器","天玑8200","屏幕","6.7英寸 OLED","内存","12GB","存储","256GB起","相机","5000万像素");
        // phone - vivo
        seed("phone","vivo","x100-pro","X100 Pro","处理器","天玑9300","屏幕","6.78英寸 OLED","内存","12GB起","存储","256GB起","相机","5000万像素");
        seed("phone","vivo","iqoo-12","iQOO 12","处理器","骁龙8 Gen3","屏幕","6.78英寸 AMOLED","内存","12GB起","存储","256GB起","相机","5000万像素");
        // laptop - macbook
        seed("laptop","macbook","macbook-pro-14-m3","MacBook Pro 14\" M3","处理器","Apple M3 Pro","屏幕","14.2英寸 Liquid Retina XDR","内存","18GB起","存储","512GB起","电池","70Wh");
        seed("laptop","macbook","macbook-air-m2","MacBook Air M2","处理器","Apple M2","屏幕","13.6英寸 Liquid Retina","内存","8GB起","存储","256GB起","电池","52.6Wh");
        // laptop - lenovo
        seed("laptop","lenovo","thinkpad-x1-carbon","ThinkPad X1 Carbon","处理器","Intel Core Ultra 7","屏幕","14英寸 IPS","内存","16GB起","存储","512GB起","重量","1.12kg");
        seed("laptop","lenovo","yoga-9i","Yoga 9i","处理器","Intel Core Ultra 7","屏幕","14英寸 OLED","内存","16GB","存储","512GB起","重量","1.39kg");
        // laptop - dell
        seed("laptop","dell","xps-15","XPS 15","处理器","Intel Core i7-13700H","屏幕","15.6英寸 OLED","内存","16GB起","存储","512GB起","显卡","RTX 4060");
        seed("laptop","dell","inspiron-15","Inspiron 15","处理器","Intel Core i5-1335U","屏幕","15.6英寸 FHD","内存","8GB起","存储","512GB起","显卡","集成显卡");
        // laptop - asus
        seed("laptop","asus","rog-zephyrus-g14","ROG Zephyrus G14","处理器","AMD Ryzen 9 7940HS","屏幕","14英寸 QHD","内存","16GB","存储","1TB","显卡","RTX 4060");
        seed("laptop","asus","zenbook-14","ZenBook 14","处理器","Intel Core Ultra 5","屏幕","14英寸 OLED","内存","16GB","存储","512GB","重量","1.2kg");
        // laptop - hp
        seed("laptop","hp","spectre-x360","Spectre x360","处理器","Intel Core Ultra 7","屏幕","14英寸 OLED","内存","16GB","存储","1TB","重量","1.41kg");
        seed("laptop","hp","envy-15","Envy 15","处理器","Intel Core i7-13700H","屏幕","15.6英寸 OLED","内存","16GB","存储","512GB","显卡","RTX 4060");
        // laptop - surface
        seed("laptop","surface","surface-pro-9","Surface Pro 9","处理器","Intel Core i5/i7","屏幕","13英寸 PixelSense","内存","8GB起","存储","128GB起","重量","879g");
        seed("laptop","surface","surface-laptop-5","Surface Laptop 5","处理器","Intel Core i5/i7","屏幕","13.5英寸 PixelSense","内存","8GB起","存储","256GB起","重量","1.27kg");
        // camera - canon
        seed("camera","canon","eos-r5","EOS R5","传感器","全画幅 4500万像素","对焦","1053点相位检测","视频","8K RAW","防抖","8级机身防抖","重量","738g");
        seed("camera","canon","eos-r50","EOS R50","传感器","APS-C 2420万像素","对焦","651点相位检测","视频","4K 30fps","防抖","数字防抖","重量","375g");
        // camera - nikon
        seed("camera","nikon","z8","Z8","传感器","全画幅 4571万像素","对焦","493点相位检测","视频","8K 60fps","防抖","6级机身防抖","重量","820g");
        seed("camera","nikon","z50","Z50","传感器","APS-C 2088万像素","对焦","209点相位检测","视频","4K 30fps","防抖","无机身防抖","重量","395g");
        // camera - sony
        seed("camera","sony","a7r-v","α7R V","传感器","全画幅 6100万像素","对焦","693点相位检测","视频","4K 60fps","防抖","8级机身防抖","重量","723g");
        seed("camera","sony","a6700","α6700","传感器","APS-C 2600万像素","对焦","759点相位检测","视频","4K 120fps","防抖","5级机身防抖","重量","493g");
        // camera - fuji
        seed("camera","fuji","x-t5","X-T5","传感器","APS-C 4020万像素","对焦","425点相位检测","视频","6.2K 30fps","防抖","7级机身防抖","重量","557g");
        seed("camera","fuji","x100vi","X100VI","传感器","APS-C 4020万像素","对焦","425点相位检测","视频","6.2K 30fps","防抖","6级机身防抖","重量","521g");
        // camera - panasonic
        seed("camera","panasonic","lumix-s5ii","LUMIX S5II","传感器","全画幅 2420万像素","对焦","779点相位检测","视频","6K 30fps","防抖","5级机身防抖","重量","740g");
        seed("camera","panasonic","lumix-g9ii","LUMIX G9II","传感器","M4/3 2521万像素","对焦","779点相位检测","视频","5.7K 60fps","防抖","8级机身防抖","重量","658g");
        // smart - apple-watch
        seed("smart","apple-watch","apple-watch-series-9","Apple Watch Series 9","处理器","S9 SiP","屏幕","45mm Always-On","续航","18小时","防水","50米","健康","血氧+心率");
        seed("smart","apple-watch","apple-watch-ultra-2","Apple Watch Ultra 2","处理器","S9 SiP","屏幕","49mm Always-On","续航","60小时","防水","100米","健康","血氧+心率+体温");
        // smart - mi-band
        seed("smart","mi-band","mi-band-8","小米手环8","屏幕","1.62英寸 AMOLED","续航","16天","防水","5ATM","健康","血氧+心率+睡眠","重量","25g");
        seed("smart","mi-band","mi-band-8-pro","小米手环8 Pro","屏幕","1.74英寸 AMOLED","续航","14天","防水","5ATM","健康","血氧+心率+睡眠","重量","35g");
        // smart - huawei-watch
        seed("smart","huawei-watch","watch-gt4","WATCH GT 4","屏幕","1.43英寸 AMOLED","续航","14天","防水","5ATM","健康","血氧+心率+体温","重量","48g");
        seed("smart","huawei-watch","watch-4-pro","WATCH 4 Pro","屏幕","1.5英寸 AMOLED","续航","21天","防水","5ATM","健康","血氧+心率+体温+ECG","重量","56g");
        // smart - fitbit
        seed("smart","fitbit","charge-6","Charge 6","屏幕","1.04英寸 AMOLED","续航","7天","防水","50米","健康","血氧+心率+ECG","重量","22g");
        seed("smart","fitbit","sense-2","Sense 2","屏幕","1.58英寸 AMOLED","续航","6天","防水","50米","健康","血氧+心率+ECG+皮肤温度","重量","40g");
        // smart - garmin
        seed("smart","garmin","fenix-7","Fenix 7","屏幕","1.3英寸 MIP","续航","18天","防水","100米","健康","血氧+心率+睡眠","重量","79g");
        seed("smart","garmin","forerunner-965","Forerunner 965","屏幕","1.4英寸 AMOLED","续航","31天","防水","50米","健康","血氧+心率+睡眠","重量","53g");
    }

    private void seed(String cat, String brand, String key, String name, String... specPairs) {
        DeviceModel m = new DeviceModel();
        m.setCategory(cat); m.setBrand(brand); m.setModelKey(key); m.setModelName(name);
        m = deviceModelRepository.save(m);
        List<DeviceSpec> specs = new ArrayList<>();
        for (int i = 0; i + 1 < specPairs.length; i += 2) {
            DeviceSpec s = new DeviceSpec();
            s.setModelId(m.getId()); s.setSpecKey(specPairs[i]); s.setSpecValue(specPairs[i+1]); s.setSortOrder(i/2);
            specs.add(s);
        }
        deviceSpecRepository.saveAll(specs);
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
}
