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
public class RiskDetectionService {

    @Autowired
    private MemoryDataStore dataStore;

    public RiskRecord detectRisk(DownloadToken downloadToken, String ipAddress, 
                                  String userAgent, String referer) {
        if (isHotlinking(downloadToken, referer)) {
            return createRiskRecord(downloadToken, ipAddress, userAgent, referer,
                    RiskRecord.RiskType.HOTLINKING, "检测到盗链行为");
        }

        if (isMultipleIpSameToken(downloadToken, ipAddress)) {
            return createRiskRecord(downloadToken, ipAddress, userAgent, referer,
                    RiskRecord.RiskType.MULTIPLE_IP_SAME_TOKEN, "同一令牌被不同IP使用");
        }

        if (isSuspiciousUserAgent(userAgent)) {
            return createRiskRecord(downloadToken, ipAddress, userAgent, referer,
                    RiskRecord.RiskType.SUSPICIOUS_USER_AGENT, "可疑的用户代理");
        }

        if (isUnusualDownloadPattern(downloadToken.getAuthorizationId())) {
            return createRiskRecord(downloadToken, ipAddress, userAgent, referer,
                    RiskRecord.RiskType.UNUSUAL_DOWNLOAD_PATTERN, "异常的下载模式");
        }

        return null;
    }

    private boolean isHotlinking(DownloadToken downloadToken, String referer) {
        if (referer == null || referer.isEmpty()) {
            return false;
        }

        String originalReferer = downloadToken.getReferer();
        if (originalReferer == null || originalReferer.isEmpty()) {
            return false;
        }

        String originalDomain = extractDomain(originalReferer);
        String currentDomain = extractDomain(referer);

        if (!originalDomain.equals(currentDomain)) {
            System.out.println("盗链检测: 原始域名=" + originalDomain + " 当前域名=" + currentDomain);
            return true;
        }

        return false;
    }

    private boolean isMultipleIpSameToken(DownloadToken downloadToken, String ipAddress) {
        String originalIp = downloadToken.getIpAddress();
        if (originalIp == null || originalIp.isEmpty()) {
            return false;
        }

        if (!originalIp.equals(ipAddress)) {
            System.out.println("多IP检测: 原始IP=" + originalIp + " 当前IP=" + ipAddress);
            return true;
        }

        return false;
    }

    private boolean isSuspiciousUserAgent(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return true;
        }

        String lowerAgent = userAgent.toLowerCase();
        
        String[] suspiciousPatterns = {
            "curl", "wget", "python", "java/", "scrapy", "bot", "spider",
            "crawler", "go-http-client", "okhttp", "restclient", "httpclient"
        };

        for (String pattern : suspiciousPatterns) {
            if (lowerAgent.contains(pattern)) {
                System.out.println("可疑用户代理检测: " + userAgent);
                return true;
            }
        }

        return false;
    }

    private boolean isUnusualDownloadPattern(String authorizationId) {
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        
        List<DownloadLog> recentDownloads = dataStore.getDownloadLogList().stream()
                .filter(log -> authorizationId.equals(log.getAuthorizationId()))
                .filter(log -> log.getCreatedAt().isAfter(fiveMinutesAgo))
                .filter(log -> log.getStatus() == DownloadLog.DownloadStatus.SUCCESS)
                .collect(Collectors.toList());

        if (recentDownloads.size() >= 3) {
            System.out.println("异常下载模式检测: 5分钟内下载了" + recentDownloads.size() + "次");
            return true;
        }

        return false;
    }

    private String extractDomain(String url) {
        if (url == null) return "";
        try {
            int start = url.indexOf("://");
            if (start == -1) start = 0;
            else start += 3;
            
            int end = url.indexOf("/", start);
            if (end == -1) end = url.length();
            
            return url.substring(start, end);
        } catch (Exception e) {
            return url;
        }
    }

    private RiskRecord createRiskRecord(DownloadToken downloadToken, String ipAddress,
                                         String userAgent, String referer,
                                         RiskRecord.RiskType riskType, String description) {
        RiskRecord riskRecord = RiskRecord.builder()
                .id(UUID.randomUUID().toString())
                .authorizationId(downloadToken.getAuthorizationId())
                .userId(downloadToken.getUserId())
                .resourceId(downloadToken.getResourceId())
                .riskType(riskType)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .referer(referer)
                .downloadToken(downloadToken.getToken())
                .description(description)
                .status(RiskRecord.RiskStatus.DETECTED)
                .createdAt(LocalDateTime.now())
                .build();

        dataStore.getRiskRecords().put(riskRecord.getId(), riskRecord);

        System.out.println("风险记录已创建: " + riskType + " - " + description);

        return riskRecord;
    }

    public List<RiskRecord> getAllRiskRecords() {
        return dataStore.getRiskRecordList();
    }

    public List<RiskRecord> getRiskRecordsByUserId(String userId) {
        return dataStore.getRiskRecordList().stream()
                .filter(record -> userId.equals(record.getUserId()))
                .collect(Collectors.toList());
    }

    public RiskRecord resolveRiskRecord(String riskRecordId, boolean isFalsePositive) {
        RiskRecord riskRecord = dataStore.getRiskRecords().get(riskRecordId);
        if (riskRecord == null) {
            throw new RuntimeException("风险记录不存在");
        }

        if (isFalsePositive) {
            riskRecord.setStatus(RiskRecord.RiskStatus.FALSE_POSITIVE);
            Authorization auth = dataStore.getAuthorizations().get(riskRecord.getAuthorizationId());
            if (auth != null && auth.getStatus() == Authorization.AuthorizationStatus.FROZEN) {
                auth.setStatus(Authorization.AuthorizationStatus.ACTIVE);
            }
        } else {
            riskRecord.setStatus(RiskRecord.RiskStatus.RESOLVED);
        }

        riskRecord.setResolvedAt(LocalDateTime.now());

        return riskRecord;
    }
}
