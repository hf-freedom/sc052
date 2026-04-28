package com.digitalasset.service;

import com.digitalasset.model.*;
import com.digitalasset.store.MemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private MemoryDataStore dataStore;

    @Autowired
    private AuthorizationService authorizationService;

    public Order createOrder(String userId, String resourceId) {
        User user = dataStore.getUsers().get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Resource resource = dataStore.getResources().get(resourceId);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }

        if (!resource.isActive() || resource.isSuspended()) {
            throw new RuntimeException("资源已下架或暂停销售");
        }

        Order order = Order.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .resourceId(resourceId)
                .price(resource.getPrice())
                .status(Order.OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        dataStore.getOrders().put(order.getId(), order);

        order.setStatus(Order.OrderStatus.PENDING_PAYMENT);
        order.setUpdatedAt(LocalDateTime.now());

        return order;
    }

    public Order payOrder(String orderId, String paymentMethod) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != Order.OrderStatus.PENDING_PAYMENT) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }

        order.setStatus(Order.OrderStatus.PAID);
        order.setPaymentMethod(paymentMethod);
        order.setTransactionId("TXN_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        order.setPaidAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        User user = dataStore.getUsers().get(order.getUserId());
        Resource resource = dataStore.getResources().get(order.getResourceId());

        Authorization authorization = authorizationService.createAuthorization(
                user, resource, order
        );

        order.setStatus(Order.OrderStatus.COMPLETED);
        order.setUpdatedAt(LocalDateTime.now());

        return order;
    }

    public Order getOrder(String orderId) {
        return dataStore.getOrders().get(orderId);
    }

    public List<Order> getOrdersByUserId(String userId) {
        return dataStore.getOrderList().stream()
                .filter(order -> userId.equals(order.getUserId()))
                .collect(Collectors.toList());
    }

    public List<Order> getAllOrders() {
        return dataStore.getOrderList();
    }
}
