package com.example.digitalforum.controller;

import com.example.digitalforum.entity.DeviceModel;
import com.example.digitalforum.entity.DeviceSpec;
import com.example.digitalforum.repository.UserRepository;
import com.example.digitalforum.service.DeviceModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
public class DeviceModelController {

    @Autowired private DeviceModelService deviceModelService;
    @Autowired private UserRepository userRepository;

    private boolean isAdmin(Long userId) {
        if (userId == null) return false;
        return userRepository.findById(userId)
            .map(u -> "admin".equals(u.getUsername()))
            .orElse(false);
    }

    @GetMapping("/api/devices/{category}")
    public ResponseEntity<?> getModelsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(Map.of("code", 200, "data", deviceModelService.getModelsByCategory(category)));
    }

    @GetMapping("/api/devices/{category}/{brand}")
    public ResponseEntity<?> getModels(@PathVariable String category, @PathVariable String brand) {
        return ResponseEntity.ok(Map.of("code", 200, "data", deviceModelService.getModels(category, brand)));
    }

    @GetMapping("/api/devices/{category}/{brand}/{modelKey}")
    public ResponseEntity<?> getModel(@PathVariable String category, @PathVariable String brand, @PathVariable String modelKey) {
        Map<String, Object> model = deviceModelService.getModelByKey(category, brand, modelKey);
        if (model == null) return ResponseEntity.status(404).body(Map.of("code", 404, "message", "Not found"));
        return ResponseEntity.ok(Map.of("code", 200, "data", model));
    }

    @PostMapping("/api/admin/devices")
    public ResponseEntity<?> createModel(@RequestParam Long userId, @RequestBody DeviceModelRequest req) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        DeviceModel saved = deviceModelService.createModel(req.getModel(), req.getSpecs());
        return ResponseEntity.ok(Map.of("code", 200, "data", saved.getId()));
    }

    @PutMapping("/api/admin/devices/{id}")
    public ResponseEntity<?> updateModel(@PathVariable Long id, @RequestParam Long userId, @RequestBody DeviceModelRequest req) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        deviceModelService.updateModel(id, req.getModel(), req.getSpecs());
        return ResponseEntity.ok(Map.of("code", 200));
    }

    @DeleteMapping("/api/admin/devices/{id}")
    public ResponseEntity<?> deleteModel(@PathVariable Long id, @RequestParam Long userId) {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        deviceModelService.deleteModel(id);
        return ResponseEntity.ok(Map.of("code", 200));
    }

    @PostMapping("/api/admin/devices/upload-image")
    public ResponseEntity<?> uploadImage(@RequestParam Long userId, @RequestParam MultipartFile file) throws IOException {
        if (!isAdmin(userId)) return ResponseEntity.status(403).body("Forbidden");
        File dir = new File(System.getProperty("user.dir") + "/uploads/device-images");
        if (!dir.exists()) dir.mkdirs();
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + (ext != null ? "." + ext : "");
        file.transferTo(new File(dir, filename));
        return ResponseEntity.ok(Map.of("code", 200, "url", "/device-images/" + filename));
    }

    @PostMapping("/api/devices/compare")
    public ResponseEntity<?> compareModels(@RequestBody List<Long> ids) {
        List<Map<String, Object>> data = ids.stream()
                .map(id -> deviceModelService.getModelById(id))
                .filter(m -> m != null)
                .collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("code", 200, "data", data));
    }

    public static class DeviceModelRequest {
        private DeviceModel model;
        private List<DeviceSpec> specs;
        public DeviceModel getModel() { return model; }
        public void setModel(DeviceModel model) { this.model = model; }
        public List<DeviceSpec> getSpecs() { return specs; }
        public void setSpecs(List<DeviceSpec> specs) { this.specs = specs; }
    }
}
