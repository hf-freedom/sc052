package com.digitalasset.service;

import com.digitalasset.model.*;
import com.digitalasset.store.MemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthorizationService {

    @Autowired
    private MemoryDataStore dataStore;

    public Authorization createAuthorization(User user, Resource resource, Order order) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endDate = now.plusDays(resource.getValidityDays());

        String enterpriseParentId = null;
        if (user.getType() == User.UserType.SUB_ACCOUNT) {
            enterpriseParentId = user.getParentId();
        } else if (user.getType() == User.UserType.ENTERPRISE) {
            enterpriseParentId = user.getId();
        }

        Authorization authorization = Authorization.builder()
                .id(UUID.randomUUID().toString())
                .userId(user.getId())
                .resourceId(resource.getId())
                .orderId(order.getId())
                .price(resource.getPrice())
                .authorizationScope(resource.getAuthorizationScope())
                .maxDownloadCount(resource.getMaxDownloadCount())
                .usedDownloadCount(0)
                .startDate(now)
                .endDate(endDate)
                .status(Authorization.AuthorizationStatus.ACTIVE)
                .watermarkText("授权用户: " + user.getUsername() + " | " + now.toString())
                .enterpriseParentId(enterpriseParentId)
                .createdAt(now)
                .updatedAt(now)
                .build();

        dataStore.getAuthorizations().put(authorization.getId(), authorization);

        System.out.println("已创建授权: " + authorization.getId() + 
                " 用户: " + user.getUsername() + 
                " 资源: " + resource.getName());

        return authorization;
    }

    public Authorization getAuthorization(String authorizationId) {
        return dataStore.getAuthorizations().get(authorizationId);
    }

    public List<Authorization> getAuthorizationsByUserId(String userId) {
        return dataStore.getAuthorizationList().stream()
                .filter(auth -> userId.equals(auth.getUserId()))
                .collect(Collectors.toList());
    }

    public List<Authorization> getAuthorizationsByEnterpriseParentId(String enterpriseParentId) {
        return dataStore.getAuthorizationList().stream()
                .filter(auth -> enterpriseParentId.equals(auth.getEnterpriseParentId()))
                .collect(Collectors.toList());
    }

    public List<Authorization> getActiveAuthorizations() {
        return dataStore.getAuthorizationList().stream()
                .filter(auth -> auth.getStatus() == Authorization.AuthorizationStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public boolean isValidForDownload(Authorization authorization, Resource resource) {
        if (authorization == null) {
            return false;
        }

        if (authorization.getStatus() != Authorization.AuthorizationStatus.ACTIVE) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(authorization.getEndDate())) {
            return false;
        }

        if (authorization.getUsedDownloadCount() >= authorization.getMaxDownloadCount()) {
            return false;
        }

        return true;
    }

    public void incrementDownloadCount(String authorizationId) {
        Authorization authorization = dataStore.getAuthorizations().get(authorizationId);
        if (authorization != null) {
            authorization.setUsedDownloadCount(authorization.getUsedDownloadCount() + 1);
            authorization.setUpdatedAt(LocalDateTime.now());

            if (authorization.getUsedDownloadCount() >= authorization.getMaxDownloadCount()) {
                System.out.println("授权 " + authorizationId + " 下载次数已用完");
            }
        }
    }

    public void expireAuthorization(String authorizationId) {
        Authorization authorization = dataStore.getAuthorizations().get(authorizationId);
        if (authorization != null && authorization.getStatus() == Authorization.AuthorizationStatus.ACTIVE) {
            authorization.setStatus(Authorization.AuthorizationStatus.EXPIRED);
            authorization.setUpdatedAt(LocalDateTime.now());
            System.out.println("授权已过期: " + authorizationId);
        }
    }

    public void freezeAuthorization(String authorizationId) {
        Authorization authorization = dataStore.getAuthorizations().get(authorizationId);
        if (authorization != null) {
            authorization.setStatus(Authorization.AuthorizationStatus.FROZEN);
            authorization.setUpdatedAt(LocalDateTime.now());
            System.out.println("授权已冻结: " + authorizationId);
        }
    }

    public void refundAuthorization(String authorizationId) {
        Authorization authorization = dataStore.getAuthorizations().get(authorizationId);
        if (authorization != null) {
            authorization.setStatus(Authorization.AuthorizationStatus.REFUNDED);
            authorization.setUpdatedAt(LocalDateTime.now());
            System.out.println("授权已退款: " + authorizationId);
        }
    }

    public List<Authorization> getAllAuthorizations() {
        return dataStore.getAuthorizationList();
    }
}
