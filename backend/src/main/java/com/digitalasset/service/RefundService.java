package com.digitalasset.service;

import com.digitalasset.model.*;
import com.digitalasset.store.MemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RefundService {

    @Autowired
    private MemoryDataStore dataStore;

    @Autowired
    private AuthorizationService authorizationService;

    public void processRefund(String orderId) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != Order.OrderStatus.COMPLETED && 
            order.getStatus() != Order.OrderStatus.PAID) {
            throw new RuntimeException("订单状态不支持退款");
        }

        List<Authorization> authorizations = dataStore.getAuthorizationList().stream()
                .filter(auth -> orderId.equals(auth.getOrderId()))
                .collect(Collectors.toList());

        for (Authorization auth : authorizations) {
            authorizationService.refundAuthorization(auth.getId());
        }

        order.setStatus(Order.OrderStatus.REFUNDED);
        order.setUpdatedAt(LocalDateTime.now());

        System.out.println("退款处理完成: 订单 " + orderId + 
                " 已退款，相关授权已失效");
    }

    public void processRefundByAuthorization(String authorizationId) {
        Authorization authorization = dataStore.getAuthorizations().get(authorizationId);
        if (authorization == null) {
            throw new RuntimeException("授权不存在");
        }

        if (authorization.getStatus() == Authorization.AuthorizationStatus.REFUNDED) {
            throw new RuntimeException("授权已退款");
        }

        if (authorization.getOrderId() != null) {
            Order order = dataStore.getOrders().get(authorization.getOrderId());
            if (order != null) {
                order.setStatus(Order.OrderStatus.REFUNDED);
                order.setUpdatedAt(LocalDateTime.now());
            }
        }

        authorizationService.refundAuthorization(authorizationId);

        System.out.println("退款处理完成: 授权 " + authorizationId + " 已退款");
    }

    public boolean canRefund(String authorizationId) {
        Authorization authorization = dataStore.getAuthorizations().get(authorizationId);
        if (authorization == null) {
            return false;
        }

        if (authorization.getStatus() != Authorization.AuthorizationStatus.ACTIVE) {
            return false;
        }

        if (authorization.getUsedDownloadCount() > 0) {
            LocalDateTime createdTime = authorization.getCreatedAt();
            LocalDateTime now = LocalDateTime.now();
            long hours = java.time.Duration.between(createdTime, now).toHours();
            return hours <= 24;
        }

        return true;
    }

    public List<Order> getRefundableOrders(String userId) {
        return dataStore.getOrderList().stream()
                .filter(order -> userId.equals(order.getUserId()))
                .filter(order -> order.getStatus() == Order.OrderStatus.COMPLETED)
                .filter(order -> {
                    List<Authorization> auths = dataStore.getAuthorizationList().stream()
                            .filter(auth -> order.getId().equals(auth.getOrderId()))
                            .collect(Collectors.toList());
                    return auths.stream().anyMatch(auth -> 
                        auth.getStatus() == Authorization.AuthorizationStatus.ACTIVE);
                })
                .collect(Collectors.toList());
    }

    public List<Authorization> getRefundableAuthorizations(String userId) {
        return dataStore.getAuthorizationList().stream()
                .filter(auth -> userId.equals(auth.getUserId()))
                .filter(auth -> auth.getStatus() == Authorization.AuthorizationStatus.ACTIVE)
                .filter(auth -> canRefund(auth.getId()))
                .collect(Collectors.toList());
    }
}
