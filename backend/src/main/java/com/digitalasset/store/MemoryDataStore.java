package com.digitalasset.store;

import com.digitalasset.model.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MemoryDataStore {

    private final Map<String, Resource> resources = new ConcurrentHashMap<>();
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Authorization> authorizations = new ConcurrentHashMap<>();
    private final Map<String, DownloadLog> downloadLogs = new ConcurrentHashMap<>();
    private final Map<String, RiskRecord> riskRecords = new ConcurrentHashMap<>();
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, DailyStatistics> dailyStatistics = new ConcurrentHashMap<>();
    private final Map<String, DownloadToken> downloadTokens = new ConcurrentHashMap<>();

    public Map<String, Resource> getResources() {
        return resources;
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public Map<String, Authorization> getAuthorizations() {
        return authorizations;
    }

    public Map<String, DownloadLog> getDownloadLogs() {
        return downloadLogs;
    }

    public Map<String, RiskRecord> getRiskRecords() {
        return riskRecords;
    }

    public Map<String, Order> getOrders() {
        return orders;
    }

    public Map<String, DailyStatistics> getDailyStatistics() {
        return dailyStatistics;
    }

    public Map<String, DownloadToken> getDownloadTokens() {
        return downloadTokens;
    }

    public void clearAll() {
        resources.clear();
        users.clear();
        authorizations.clear();
        downloadLogs.clear();
        riskRecords.clear();
        orders.clear();
        dailyStatistics.clear();
        downloadTokens.clear();
    }

    public List<Resource> getResourceList() {
        return new ArrayList<>(resources.values());
    }

    public List<User> getUserList() {
        return new ArrayList<>(users.values());
    }

    public List<Authorization> getAuthorizationList() {
        return new ArrayList<>(authorizations.values());
    }

    public List<DownloadLog> getDownloadLogList() {
        return new ArrayList<>(downloadLogs.values());
    }

    public List<RiskRecord> getRiskRecordList() {
        return new ArrayList<>(riskRecords.values());
    }

    public List<Order> getOrderList() {
        return new ArrayList<>(orders.values());
    }

    public List<DailyStatistics> getDailyStatisticsList() {
        return new ArrayList<>(dailyStatistics.values());
    }

    public List<DownloadToken> getDownloadTokenList() {
        return new ArrayList<>(downloadTokens.values());
    }
}
