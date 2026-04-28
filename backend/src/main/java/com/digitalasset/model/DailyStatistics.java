package com.digitalasset.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyStatistics {

    private String id;

    private LocalDate date;

    private int totalSales;

    private BigDecimal totalRevenue;

    private int totalDownloads;

    private int activeAuthorizations;

    private int expiredAuthorizations;

    private int suspendedAuthorizations;

    private int refundedAuthorizations;

    private int frozenAuthorizations;

    private int riskRecords;

    private LocalDate createdAt;
}
