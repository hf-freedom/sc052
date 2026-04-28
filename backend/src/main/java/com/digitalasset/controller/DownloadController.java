package com.digitalasset.controller;

import com.digitalasset.model.DownloadLog;
import com.digitalasset.model.DownloadToken;
import com.digitalasset.service.DownloadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/download")
@CrossOrigin(origins = "http://localhost:3001")
public class DownloadController {

    @Autowired
    private DownloadService downloadService;

    @PostMapping("/token")
    public ResponseEntity<Map<String, Object>> generateDownloadToken(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        Map<String, Object> result = new HashMap<>();

        try {
            String userId = request.get("userId");
            String authorizationId = request.get("authorizationId");
            String ipAddress = getClientIp(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            String referer = httpRequest.getHeader("Referer");

            DownloadToken token = downloadService.generateDownloadToken(
                    userId, authorizationId, ipAddress, userAgent, referer
            );

            result.put("success", true);
            result.put("message", "下载令牌生成成功");
            result.put("data", token);
            result.put("downloadUrl", "/api/download/file?token=" + token.getToken());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/file")
    public ResponseEntity<Map<String, Object>> downloadFile(
            @RequestParam String token,
            HttpServletRequest httpRequest) {
        Map<String, Object> result = new HashMap<>();

        try {
            String ipAddress = getClientIp(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            String referer = httpRequest.getHeader("Referer");

            DownloadLog downloadLog = downloadService.validateAndDownload(
                    token, ipAddress, userAgent, referer
            );

            result.put("success", true);
            result.put("message", "下载验证通过，可以下载");
            result.put("data", downloadLog);
            result.put("watermarkFilePath", downloadLog.getWatermarkFilePath());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/logs/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserDownloadLogs(@PathVariable String userId) {
        List<DownloadLog> logs = downloadService.getDownloadLogsByUserId(userId);
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", logs);
        result.put("total", logs.size());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/logs/authorization/{authorizationId}")
    public ResponseEntity<Map<String, Object>> getAuthorizationDownloadLogs(@PathVariable String authorizationId) {
        List<DownloadLog> logs = downloadService.getDownloadLogsByAuthorizationId(authorizationId);
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", logs);
        result.put("total", logs.size());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/logs")
    public ResponseEntity<Map<String, Object>> getAllDownloadLogs() {
        List<DownloadLog> logs = downloadService.getAllDownloadLogs();
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", logs);
        result.put("total", logs.size());

        return ResponseEntity.ok(result);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
