package com.digitalasset.controller;

import com.digitalasset.model.Resource;
import com.digitalasset.store.MemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/resources")
@CrossOrigin(origins = "http://localhost:3001")
public class ResourceController {

    @Autowired
    private MemoryDataStore dataStore;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllResources(
            @RequestParam(required = false) String type) {
        List<Resource> resources = dataStore.getResourceList().stream()
                .filter(r -> type == null || type.equals(r.getType()))
                .filter(r -> !r.isSuspended())
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", resources);
        result.put("total", resources.size());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getResource(@PathVariable String id) {
        Resource resource = dataStore.getResources().get(id);
        Map<String, Object> result = new HashMap<>();

        if (resource == null) {
            result.put("success", false);
            result.put("message", "资源不存在");
            return ResponseEntity.ok(result);
        }

        if (resource.isSuspended()) {
            result.put("success", false);
            result.put("message", "资源已下架");
            return ResponseEntity.ok(result);
        }

        result.put("success", true);
        result.put("data", resource);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/admin/all")
    public ResponseEntity<Map<String, Object>> getAllResourcesAdmin() {
        List<Resource> resources = dataStore.getResourceList();

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", resources);
        result.put("total", resources.size());

        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/suspend")
    public ResponseEntity<Map<String, Object>> suspendResource(@PathVariable String id) {
        Resource resource = dataStore.getResources().get(id);
        Map<String, Object> result = new HashMap<>();

        if (resource == null) {
            result.put("success", false);
            result.put("message", "资源不存在");
            return ResponseEntity.ok(result);
        }

        resource.setSuspended(true);
        resource.setUpdatedAt(java.time.LocalDateTime.now());

        result.put("success", true);
        result.put("message", "资源已下架");
        result.put("data", resource);

        System.out.println("资源已下架: " + resource.getName());

        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<Map<String, Object>> activateResource(@PathVariable String id) {
        Resource resource = dataStore.getResources().get(id);
        Map<String, Object> result = new HashMap<>();

        if (resource == null) {
            result.put("success", false);
            result.put("message", "资源不存在");
            return ResponseEntity.ok(result);
        }

        resource.setSuspended(false);
        resource.setUpdatedAt(java.time.LocalDateTime.now());

        result.put("success", true);
        result.put("message", "资源已上架");
        result.put("data", resource);

        System.out.println("资源已上架: " + resource.getName());

        return ResponseEntity.ok(result);
    }
}
