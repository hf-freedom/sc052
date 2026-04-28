package com.digitalasset.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskRecord {

    private String id;

    private String authorizationId;

    private String userId;

    private String resourceId;

    private RiskType riskType;

    private String ipAddress;

    private String userAgent;

    private String referer;

    private String downloadToken;

    private String description;

    private RiskStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    public enum RiskType {
        HOTLINKING,
        MULTIPLE_IP_SAME_TOKEN,
        SUSPICIOUS_USER_AGENT,
        UNUSUAL_DOWNLOAD_PATTERN,
        TOKEN_THEFT
    }

    public enum RiskStatus {
        DETECTED,
        INVESTIGATING,
        RESOLVED,
        FALSE_POSITIVE
    }
}
