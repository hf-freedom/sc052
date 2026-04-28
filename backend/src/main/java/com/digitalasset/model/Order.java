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
public class Order {

    private String id;

    private String userId;

    private String resourceId;

    private BigDecimal price;

    private OrderStatus status;

    private String paymentMethod;

    private String transactionId;

    private LocalDateTime paidAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public enum OrderStatus {
        CREATED,
        PENDING_PAYMENT,
        PAID,
        COMPLETED,
        CANCELLED,
        REFUNDED
    }
}
