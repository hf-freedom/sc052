package com.digitalasset.service;

import com.digitalasset.model.*;
import com.digitalasset.store.MemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EnterpriseAuthorizationService {

    @Autowired
    private MemoryDataStore dataStore;

    @Autowired
    private AuthorizationService authorizationService;

    public User createSubAccount(String enterpriseUserId, String username, String password, String email) {
        User enterpriseUser = dataStore.getUsers().get(enterpriseUserId);
        if (enterpriseUser == null || enterpriseUser.getType() != User.UserType.ENTERPRISE) {
            throw new RuntimeException("不是有效的企业用户");
        }

        User subAccount = User.builder()
                .id(UUID.randomUUID().toString())
                .username(username)
                .password(password)
                .email(email)
                .type(User.UserType.SUB_ACCOUNT)
                .parentId(enterpriseUserId)
                .isActive(true)
                .createdAt(java.time.LocalDateTime.now())
                .updatedAt(java.time.LocalDateTime.now())
                .build();

        dataStore.getUsers().put(subAccount.getId(), subAccount);

        if (enterpriseUser.getSubAccountIds() == null) {
            enterpriseUser.setSubAccountIds(new ArrayList<>());
        }
        enterpriseUser.getSubAccountIds().add(subAccount.getId());
        enterpriseUser.setUpdatedAt(java.time.LocalDateTime.now());

        System.out.println("企业用户 " + enterpriseUser.getUsername() + " 创建子账号: " + username);

        return subAccount;
    }

    public List<Authorization> getSharedAuthorizations(String subAccountId) {
        User subAccount = dataStore.getUsers().get(subAccountId);
        if (subAccount == null || subAccount.getType() != User.UserType.SUB_ACCOUNT) {
            throw new RuntimeException("不是有效的子账号");
        }

        String enterpriseParentId = subAccount.getParentId();

        return authorizationService.getAuthorizationsByEnterpriseParentId(enterpriseParentId).stream()
                .filter(auth -> auth.getStatus() == Authorization.AuthorizationStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public boolean canSubAccountUseAuthorization(String subAccountId, String authorizationId) {
        Authorization authorization = dataStore.getAuthorizations().get(authorizationId);
        if (authorization == null) {
            return false;
        }

        User subAccount = dataStore.getUsers().get(subAccountId);
        if (subAccount == null || subAccount.getType() != User.UserType.SUB_ACCOUNT) {
            return false;
        }

        if (authorization.getEnterpriseParentId() == null) {
            return false;
        }

        return authorization.getEnterpriseParentId().equals(subAccount.getParentId());
    }

    public List<User> getSubAccounts(String enterpriseUserId) {
        User enterpriseUser = dataStore.getUsers().get(enterpriseUserId);
        if (enterpriseUser == null || enterpriseUser.getType() != User.UserType.ENTERPRISE) {
            throw new RuntimeException("不是有效的企业用户");
        }

        List<String> subAccountIds = enterpriseUser.getSubAccountIds();
        if (subAccountIds == null || subAccountIds.isEmpty()) {
            return new ArrayList<>();
        }

        return subAccountIds.stream()
                .map(id -> dataStore.getUsers().get(id))
                .filter(user -> user != null)
                .collect(Collectors.toList());
    }

    public User getEnterpriseUserBySubAccount(String subAccountId) {
        User subAccount = dataStore.getUsers().get(subAccountId);
        if (subAccount == null || subAccount.getParentId() == null) {
            return null;
        }
        return dataStore.getUsers().get(subAccount.getParentId());
    }

    public int getTotalDownloadsForEnterprise(String enterpriseUserId) {
        List<Authorization> authorizations = authorizationService.getAuthorizationsByEnterpriseParentId(enterpriseUserId);
        return authorizations.stream()
                .mapToInt(Authorization::getUsedDownloadCount)
                .sum();
    }

    public int getRemainingDownloadsForEnterprise(String enterpriseUserId, String authorizationId) {
        Authorization authorization = dataStore.getAuthorizations().get(authorizationId);
        if (authorization == null || !enterpriseUserId.equals(authorization.getEnterpriseParentId())) {
            return 0;
        }
        return authorization.getMaxDownloadCount() - authorization.getUsedDownloadCount();
    }
}
