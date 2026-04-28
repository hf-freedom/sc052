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
public class DownloadToken {

    private String id;

    private String token;

    private String authorizationId;

    private String userId;

    private String resourceId;

    private String ipAddress;

    private String userAgent;

    private String referer;

    private boolean isUsed;

    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    private LocalDateTime usedAt;
}
