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
public class DownloadService {

    @Autowired
    private MemoryDataStore dataStore;

    @Autowired
    private AuthorizationService authorizationService;

    @Autowired
    private RiskDetectionService riskDetectionService;

    public DownloadToken generateDownloadToken(String userId, String authorizationId,
                                                String ipAddress, String userAgent, String referer) {
        Authorization authorization = dataStore.getAuthorizations().get(authorizationId);
        if (authorization == null) {
            throw new RuntimeException("授权不存在");
        }

        if (!userId.equals(authorization.getUserId())) {
            User user = dataStore.getUsers().get(userId);
            if (user == null || !authorization.getEnterpriseParentId().equals(user.getParentId())) {
                throw new RuntimeException("无权访问该授权");
            }
        }

        Resource resource = dataStore.getResources().get(authorization.getResourceId());

        if (resource.isSuspended()) {
            throw new RuntimeException("资源已下架，无法下载");
        }

        if (!authorizationService.isValidForDownload(authorization, resource)) {
            DownloadLog.DownloadStatus status;
            if (authorization.getStatus() == Authorization.AuthorizationStatus.EXPIRED) {
                status = DownloadLog.DownloadStatus.EXPIRED;
            } else if (authorization.getUsedDownloadCount() >= authorization.getMaxDownloadCount()) {
                status = DownloadLog.DownloadStatus.COUNT_EXCEEDED;
            } else {
                status = DownloadLog.DownloadStatus.UNAUTHORIZED;
            }
            createDownloadLog(authorization, ipAddress, userAgent, referer, null, status);
            throw new RuntimeException("授权无效: " + status.name());
        }

        String token = UUID.randomUUID().toString().replace("-", "").toLowerCase();

        DownloadToken downloadToken = DownloadToken.builder()
                .id(UUID.randomUUID().toString())
                .token(token)
                .authorizationId(authorizationId)
                .userId(userId)
                .resourceId(authorization.getResourceId())
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .referer(referer)
                .isUsed(false)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(30))
                .build();

        dataStore.getDownloadTokens().put(downloadToken.getId(), downloadToken);

        return downloadToken;
    }

    public DownloadLog validateAndDownload(String token, String ipAddress, String userAgent, String referer) {
        DownloadToken downloadToken = findDownloadTokenByToken(token);
        if (downloadToken == null) {
            throw new RuntimeException("下载令牌无效");
        }

        if (downloadToken.isUsed()) {
            throw new RuntimeException("下载令牌已使用");
        }

        if (LocalDateTime.now().isAfter(downloadToken.getExpiresAt())) {
            throw new RuntimeException("下载令牌已过期");
        }

        RiskRecord riskRecord = riskDetectionService.detectRisk(downloadToken, ipAddress, userAgent, referer);
        if (riskRecord != null) {
            authorizationService.freezeAuthorization(downloadToken.getAuthorizationId());
            createDownloadLog(
                    dataStore.getAuthorizations().get(downloadToken.getAuthorizationId()),
                    ipAddress, userAgent, referer, token, DownloadLog.DownloadStatus.RISK_DETECTED
            );
            throw new RuntimeException("检测到风险操作，授权已冻结");
        }

        Authorization authorization = dataStore.getAuthorizations().get(downloadToken.getAuthorizationId());
        Resource resource = dataStore.getResources().get(authorization.getResourceId());

        if (!authorizationService.isValidForDownload(authorization, resource)) {
            DownloadLog.DownloadStatus status;
            if (authorization.getStatus() == Authorization.AuthorizationStatus.EXPIRED) {
                status = DownloadLog.DownloadStatus.EXPIRED;
            } else if (authorization.getUsedDownloadCount() >= authorization.getMaxDownloadCount()) {
                status = DownloadLog.DownloadStatus.COUNT_EXCEEDED;
            } else {
                status = DownloadLog.DownloadStatus.UNAUTHORIZED;
            }
            createDownloadLog(authorization, ipAddress, userAgent, referer, token, status);
            throw new RuntimeException("授权无效: " + status.name());
        }

        String watermarkFilePath = generateWatermarkVersion(authorization, resource);

        authorizationService.incrementDownloadCount(authorization.getId());

        downloadToken.setUsed(true);
        downloadToken.setUsedAt(LocalDateTime.now());

        DownloadLog downloadLog = createDownloadLog(
                authorization, ipAddress, userAgent, referer, token, DownloadLog.DownloadStatus.SUCCESS
        );
        downloadLog.setWatermarkFilePath(watermarkFilePath);

        return downloadLog;
    }

    private DownloadToken findDownloadTokenByToken(String token) {
        return dataStore.getDownloadTokenList().stream()
                .filter(dt -> token.equals(dt.getToken()))
                .findFirst()
                .orElse(null);
    }

    private DownloadLog createDownloadLog(Authorization authorization, String ipAddress,
                                           String userAgent, String referer, String token,
                                           DownloadLog.DownloadStatus status) {
        DownloadLog downloadLog = DownloadLog.builder()
                .id(UUID.randomUUID().toString())
                .authorizationId(authorization.getId())
                .userId(authorization.getUserId())
                .resourceId(authorization.getResourceId())
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .referer(referer)
                .downloadToken(token)
                .status(status)
                .createdAt(LocalDateTime.now())
                .build();

        dataStore.getDownloadLogs().put(downloadLog.getId(), downloadLog);

        System.out.println("下载日志: " + status + " - 用户: " + authorization.getUserId() + 
                " 资源: " + authorization.getResourceId());

        return downloadLog;
    }

    private String generateWatermarkVersion(Authorization authorization, Resource resource) {
        String watermarkText = authorization.getWatermarkText();
        System.out.println("生成水印版本: " + watermarkText);
        return "/watermarked/" + resource.getId() + "_" + authorization.getUserId() + ".zip";
    }

    public List<DownloadLog> getDownloadLogsByUserId(String userId) {
        return dataStore.getDownloadLogList().stream()
                .filter(log -> userId.equals(log.getUserId()))
                .collect(Collectors.toList());
    }

    public List<DownloadLog> getDownloadLogsByAuthorizationId(String authorizationId) {
        return dataStore.getDownloadLogList().stream()
                .filter(log -> authorizationId.equals(log.getAuthorizationId()))
                .collect(Collectors.toList());
    }

    public List<DownloadLog> getAllDownloadLogs() {
        return dataStore.getDownloadLogList();
    }
}
