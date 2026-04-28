package com.digitalasset.controller;

import com.digitalasset.model.Order;
import com.digitalasset.service.OrderService;
import com.digitalasset.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3001")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private RefundService refundService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, String> request) {
        String userId = request.get("userId");
        String resourceId = request.get("resourceId");

        Map<String, Object> result = new HashMap<>();

        try {
            Order order = orderService.createOrder(userId, resourceId);
            result.put("success", true);
            result.put("message", "订单创建成功");
            result.put("data", order);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/{orderId}/pay")
    public ResponseEntity<Map<String, Object>> payOrder(
            @PathVariable String orderId,
            @RequestBody(required = false) Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();

        try {
            String paymentMethod = "ALIPAY";
            if (request != null && request.get("paymentMethod") != null) {
                paymentMethod = request.get("paymentMethod");
            }

            Order order = orderService.payOrder(orderId, paymentMethod);
            result.put("success", true);
            result.put("message", "支付成功，授权已生成");
            result.put("data", order);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable String orderId) {
        Order order = orderService.getOrder(orderId);
        Map<String, Object> result = new HashMap<>();

        if (order == null) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return ResponseEntity.ok(result);
        }

        result.put("success", true);
        result.put("data", order);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserOrders(@PathVariable String userId) {
        List<Order> orders = orderService.getOrdersByUserId(userId);
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", orders);
        result.put("total", orders.size());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/{orderId}/refund")
    public ResponseEntity<Map<String, Object>> refundOrder(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();

        try {
            refundService.processRefund(orderId);
            result.put("success", true);
            result.put("message", "退款成功，授权已失效");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("data", orders);
        result.put("total", orders.size());

        return ResponseEntity.ok(result);
    }
}
