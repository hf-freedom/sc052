package com.digitalasset.controller;

import com.digitalasset.model.DailyStatistics;
import com.digitalasset.model.RiskRecord;
import com.digitalasset.service.RiskDetectionService;
import com.digitalasset.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3001")
public class AdminController {

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @Autowired
    private RiskDetectionService riskDetectionService;

    @PostMapping("/tasks/expire-authorizations")
    public ResponseEntity<Map<String, Object>> triggerExpiration() {
        Map<String, Object> result = new HashMap<>();

        try {
            scheduledTaskService.triggerExpirationCheck();
            result.put("success", true);
            result.put("message", "授权过期检查任务已执行");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/tasks/generate-statistics")
    public ResponseEntity<Map<String, Object>> triggerStatistics() {
        Map<String, Object> result = new HashMap<>();

        try {
            scheduledTaskService.triggerStatisticsGeneration();
            result.put("success", true);
            result.put("message", "每日统计任务已执行");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        List<DailyStatistics> statistics = scheduledTaskService.getAllStatistics();
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", statistics);
        result.put("total", statistics.size());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/risks")
    public ResponseEntity<Map<String, Object>> getAllRisks() {
        List<RiskRecord> risks = riskDetectionService.getAllRiskRecords();
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", risks);
        result.put("total", risks.size());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/risks/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserRisks(@PathVariable String userId) {
        List<RiskRecord> risks = riskDetectionService.getRiskRecordsByUserId(userId);
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", risks);
        result.put("total", risks.size());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/risks/{riskId}/resolve")
    public ResponseEntity<Map<String, Object>> resolveRisk(
            @PathVariable String riskId,
            @RequestBody Map<String, Boolean> request) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean isFalsePositive = request != null && Boolean.TRUE.equals(request.get("isFalsePositive"));
            RiskRecord record = riskDetectionService.resolveRiskRecord(riskId, isFalsePositive);

            result.put("success", true);
            result.put("message", isFalsePositive ? "已标记为误报，授权已恢复" : "风险已处理");
            result.put("data", record);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> data = new HashMap<>();

        List<DailyStatistics> statistics = scheduledTaskService.getAllStatistics();
        List<RiskRecord> risks = riskDetectionService.getAllRiskRecords();

        data.put("totalStatistics", statistics.size());
        data.put("totalRisks", risks.size());

        long pendingRisks = risks.stream()
                .filter(r -> r.getStatus() == RiskRecord.RiskStatus.DETECTED || 
                              r.getStatus() == RiskRecord.RiskStatus.INVESTIGATING)
                .count();
        data.put("pendingRisks", pendingRisks);

        result.put("success", true);
        result.put("data", data);

        return ResponseEntity.ok(result);
    }
}
