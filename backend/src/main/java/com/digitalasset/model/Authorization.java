package com.digitalasset.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Authorization {

    private String id;

    private String userId;

    private String resourceId;

    private String orderId;

    private BigDecimal price;

    private String authorizationScope;

    private Integer maxDownloadCount;

    private Integer usedDownloadCount;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private AuthorizationStatus status;

    private String watermarkText;

    private String enterpriseParentId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public enum AuthorizationStatus {
        PENDING_PAYMENT,
        ACTIVE,
        EXPIRED,
        SUSPENDED,
        REFUNDED,
        FROZEN
    }
}
