package com.digitalasset.controller;

import com.digitalasset.model.User;
import com.digitalasset.service.EnterpriseAuthorizationService;
import com.digitalasset.store.MemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3001")
public class UserController {

    @Autowired
    private MemoryDataStore dataStore;

    @Autowired
    private EnterpriseAuthorizationService enterpriseService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        Map<String, Object> result = new HashMap<>();

        User user = dataStore.getUserList().stream()
                .filter(u -> username.equals(u.getUsername()))
                .findFirst()
                .orElse(null);

        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return ResponseEntity.ok(result);
        }

        if (!password.equals(user.getPassword())) {
            result.put("success", false);
            result.put("message", "密码错误");
            return ResponseEntity.ok(result);
        }

        if (!user.isActive()) {
            result.put("success", false);
            result.put("message", "用户已被禁用");
            return ResponseEntity.ok(result);
        }

        result.put("success", true);
        result.put("message", "登录成功");
        result.put("data", user);

        System.out.println("用户登录: " + username);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable String id) {
        User user = dataStore.getUsers().get(id);
        Map<String, Object> result = new HashMap<>();

        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return ResponseEntity.ok(result);
        }

        result.put("success", true);
        result.put("data", user);

        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();

        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            result.put("success", false);
            result.put("message", "用户名不能为空");
            return ResponseEntity.ok(result);
        }

        boolean exists = dataStore.getUserList().stream()
                .anyMatch(u -> user.getUsername().equals(u.getUsername()));
        if (exists) {
            result.put("success", false);
            result.put("message", "用户名已存在");
            return ResponseEntity.ok(result);
        }

        if (user.getId() == null || user.getId().isEmpty()) {
            user.setId(UUID.randomUUID().toString());
        }
        user.setActive(true);
        user.setCreatedAt(java.time.LocalDateTime.now());
        user.setUpdatedAt(java.time.LocalDateTime.now());

        if (user.getType() == null) {
            user.setType(User.UserType.INDIVIDUAL);
        }

        dataStore.getUsers().put(user.getId(), user);

        result.put("success", true);
        result.put("message", "用户创建成功");
        result.put("data", user);

        System.out.println("用户创建: " + user.getUsername() + " 类型: " + user.getType());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/{enterpriseId}/sub-accounts")
    public ResponseEntity<Map<String, Object>> createSubAccount(
            @PathVariable String enterpriseId,
            @RequestBody Map<String, String> subAccountInfo) {
        Map<String, Object> result = new HashMap<>();

        try {
            User subAccount = enterpriseService.createSubAccount(
                    enterpriseId,
                    subAccountInfo.get("username"),
                    subAccountInfo.get("password"),
                    subAccountInfo.get("email")
            );

            result.put("success", true);
            result.put("message", "子账号创建成功");
            result.put("data", subAccount);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{enterpriseId}/sub-accounts")
    public ResponseEntity<Map<String, Object>> getSubAccounts(@PathVariable String enterpriseId) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<User> subAccounts = enterpriseService.getSubAccounts(enterpriseId);
            result.put("success", true);
            result.put("data", subAccounts);
            result.put("total", subAccounts.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        List<User> users = dataStore.getUserList();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", users);
        result.put("total", users.size());

        return ResponseEntity.ok(result);
    }
}
