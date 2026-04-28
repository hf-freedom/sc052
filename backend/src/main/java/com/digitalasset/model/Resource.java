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
public class Resource {

    private String id;

    private String name;

    private String type;

    private String description;

    private BigDecimal price;

    private String authorizationScope;

    private Integer maxDownloadCount;

    private Integer validityDays;

    private String filePath;

    private String originalFileName;

    private String fileSize;

    private String fileType;

    private boolean isActive;

    private boolean isSuspended;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
