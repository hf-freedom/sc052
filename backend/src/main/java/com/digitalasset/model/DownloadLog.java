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
public class DownloadLog {

    private String id;

    private String authorizationId;

    private String userId;

    private String resourceId;

    private String ipAddress;

    private String userAgent;

    private String referer;

    private String downloadToken;

    private DownloadStatus status;

    private String watermarkFilePath;

    private LocalDateTime createdAt;

    public enum DownloadStatus {
        SUCCESS,
        FAILED,
        UNAUTHORIZED,
        COUNT_EXCEEDED,
        EXPIRED,
        RESOURCE_SUSPENDED,
        RISK_DETECTED
    }
}
