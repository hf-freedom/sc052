package com.digitalasset.service;

import com.digitalasset.model.*;
import com.digitalasset.store.MemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ScheduledTaskService {

    @Autowired
    private MemoryDataStore dataStore;

    @Autowired
    private AuthorizationService authorizationService;

    @Scheduled(cron = "0 0 1 * * ?")
    public void expireAuthorizations() {
        System.out.println("执行定时任务: 检查并过期授权");
        LocalDateTime now = LocalDateTime.now();

        List<Authorization> activeAuthorizations = dataStore.getAuthorizationList().stream()
                .filter(auth -> auth.getStatus() == Authorization.AuthorizationStatus.ACTIVE)
                .collect(Collectors.toList());

        int expiredCount = 0;
        for (Authorization auth : activeAuthorizations) {
            if (now.isAfter(auth.getEndDate())) {
                authorizationService.expireAuthorization(auth.getId());
                expiredCount++;
            }
        }

        System.out.println("定时任务完成: 过期了 " + expiredCount + " 个授权");
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void generateDailyStatistics() {
        System.out.println("执行定时任务: 生成每日统计数据");
        
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        List<Order> yesterdayOrders = dataStore.getOrderList().stream()
                .filter(order -> {
                    if (order.getPaidAt() == null) return false;
                    LocalDate paidDate = order.getPaidAt().toLocalDate();
                    return paidDate.equals(yesterday);
                })
                .collect(Collectors.toList());

        List<DownloadLog> yesterdayDownloads = dataStore.getDownloadLogList().stream()
                .filter(log -> {
                    LocalDate logDate = log.getCreatedAt().toLocalDate();
                    return logDate.equals(yesterday);
                })
                .collect(Collectors.toList());

        List<RiskRecord> yesterdayRisks = dataStore.getRiskRecordList().stream()
                .filter(record -> {
                    LocalDate recordDate = record.getCreatedAt().toLocalDate();
                    return recordDate.equals(yesterday);
                })
                .collect(Collectors.toList());

        int totalSales = yesterdayOrders.size();
        BigDecimal totalRevenue = yesterdayOrders.stream()
                .map(Order::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalDownloads = (int) yesterdayDownloads.stream()
                .filter(log -> log.getStatus() == DownloadLog.DownloadStatus.SUCCESS)
                .count();

        List<Authorization> currentAuthorizations = dataStore.getAuthorizationList();
        int activeAuthorizations = (int) currentAuthorizations.stream()
                .filter(auth -> auth.getStatus() == Authorization.AuthorizationStatus.ACTIVE)
                .count();
        int expiredAuthorizations = (int) currentAuthorizations.stream()
                .filter(auth -> auth.getStatus() == Authorization.AuthorizationStatus.EXPIRED)
                .count();
        int suspendedAuthorizations = (int) currentAuthorizations.stream()
                .filter(auth -> auth.getStatus() == Authorization.AuthorizationStatus.SUSPENDED)
                .count();
        int refundedAuthorizations = (int) currentAuthorizations.stream()
                .filter(auth -> auth.getStatus() == Authorization.AuthorizationStatus.REFUNDED)
                .count();
        int frozenAuthorizations = (int) currentAuthorizations.stream()
                .filter(auth -> auth.getStatus() == Authorization.AuthorizationStatus.FROZEN)
                .count();

        DailyStatistics statistics = DailyStatistics.builder()
                .id(UUID.randomUUID().toString())
                .date(yesterday)
                .totalSales(totalSales)
                .totalRevenue(totalRevenue)
                .totalDownloads(totalDownloads)
                .activeAuthorizations(activeAuthorizations)
                .expiredAuthorizations(expiredAuthorizations)
                .suspendedAuthorizations(suspendedAuthorizations)
                .refundedAuthorizations(refundedAuthorizations)
                .frozenAuthorizations(frozenAuthorizations)
                .riskRecords(yesterdayRisks.size())
                .createdAt(LocalDate.now())
                .build();

        dataStore.getDailyStatistics().put(statistics.getId(), statistics);

        System.out.println("每日统计生成完成:");
        System.out.println("  日期: " + yesterday);
        System.out.println("  销售笔数: " + totalSales);
        System.out.println("  销售金额: " + totalRevenue);
        System.out.println("  下载次数: " + totalDownloads);
        System.out.println("  活跃授权: " + activeAuthorizations);
        System.out.println("  风险记录: " + yesterdayRisks.size());
    }

    public void triggerExpirationCheck() {
        expireAuthorizations();
    }

    public void triggerStatisticsGeneration() {
        generateDailyStatistics();
    }

    public List<DailyStatistics> getAllStatistics() {
        return dataStore.getDailyStatisticsList();
    }
}
