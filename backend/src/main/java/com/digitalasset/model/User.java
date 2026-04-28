package com.digitalasset.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private String id;

    private String username;

    private String password;

    private String email;

    private UserType type;

    private String companyName;

    private String parentId;

    private List<String> subAccountIds;

    private boolean isActive;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public enum UserType {
        INDIVIDUAL,
        ENTERPRISE,
        SUB_ACCOUNT
    }
}
