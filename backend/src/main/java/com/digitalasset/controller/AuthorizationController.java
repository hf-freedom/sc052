package com.digitalasset.controller;

import com.digitalasset.model.Authorization;
import com.digitalasset.service.AuthorizationService;
import com.digitalasset.service.EnterpriseAuthorizationService;
import com.digitalasset.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/authorizations")
@CrossOrigin(origins = "http://localhost:3001")
public class AuthorizationController {

    @Autowired
    private AuthorizationService authorizationService;

    @Autowired
    private EnterpriseAuthorizationService enterpriseService;

    @Autowired
    private RefundService refundService;

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getAuthorization(@PathVariable String id) {
        Authorization auth = authorizationService.getAuthorization(id);
        Map<String, Object> result = new HashMap<>();

        if (auth == null) {
            result.put("success", false);
            result.put("message", "授权不存在");
            return ResponseEntity.ok(result);
        }

        result.put("success", true);
        result.put("data", auth);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserAuthorizations(@PathVariable String userId) {
        List<Authorization> authorizations = authorizationService.getAuthorizationsByUserId(userId);
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", authorizations);
        result.put("total", authorizations.size());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/enterprise/{enterpriseId}")
    public ResponseEntity<Map<String, Object>> getEnterpriseAuthorizations(@PathVariable String enterpriseId) {
        List<Authorization> authorizations = authorizationService.getAuthorizationsByEnterpriseParentId(enterpriseId);
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", authorizations);
        result.put("total", authorizations.size());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/sub-account/{subAccountId}/shared")
    public ResponseEntity<Map<String, Object>> getSharedAuthorizations(@PathVariable String subAccountId) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Authorization> authorizations = enterpriseService.getSharedAuthorizations(subAccountId);
            result.put("success", true);
            result.put("data", authorizations);
            result.put("total", authorizations.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<Map<String, Object>> refundAuthorization(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (!refundService.canRefund(id)) {
                result.put("success", false);
                result.put("message", "该授权不支持退款（已下载或超过24小时）");
                return ResponseEntity.ok(result);
            }

            refundService.processRefundByAuthorization(id);
            result.put("success", true);
            result.put("message", "退款成功，授权已失效");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}/can-refund")
    public ResponseEntity<Map<String, Object>> canRefund(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();

        boolean canRefund = refundService.canRefund(id);
        result.put("success", true);
        result.put("data", canRefund);

        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllAuthorizations() {
        List<Authorization> authorizations = authorizationService.getAllAuthorizations();
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", authorizations);
        result.put("total", authorizations.size());

        return ResponseEntity.ok(result);
    }
}
