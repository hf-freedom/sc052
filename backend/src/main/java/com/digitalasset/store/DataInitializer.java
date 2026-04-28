package com.digitalasset.store;

import com.digitalasset.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private MemoryDataStore dataStore;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("正在初始化基础数据...");
        initializeUsers();
        initializeResources();
        System.out.println("基础数据初始化完成!");
    }

    private void initializeUsers() {
        User user1 = User.builder()
                .id(UUID.randomUUID().toString())
                .username("individual_user")
                .password("123456")
                .email("individual@example.com")
                .type(User.UserType.INDIVIDUAL)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        dataStore.getUsers().put(user1.getId(), user1);

        User enterpriseUser = User.builder()
                .id(UUID.randomUUID().toString())
                .username("enterprise_admin")
                .password("123456")
                .email("admin@company.com")
                .type(User.UserType.ENTERPRISE)
                .companyName("示例科技有限公司")
                .subAccountIds(new ArrayList<>())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        dataStore.getUsers().put(enterpriseUser.getId(), enterpriseUser);

        User subAccount1 = User.builder()
                .id(UUID.randomUUID().toString())
                .username("sub_account_1")
                .password("123456")
                .email("sub1@company.com")
                .type(User.UserType.SUB_ACCOUNT)
                .parentId(enterpriseUser.getId())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        dataStore.getUsers().put(subAccount1.getId(), subAccount1);

        User subAccount2 = User.builder()
                .id(UUID.randomUUID().toString())
                .username("sub_account_2")
                .password("123456")
                .email("sub2@company.com")
                .type(User.UserType.SUB_ACCOUNT)
                .parentId(enterpriseUser.getId())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        dataStore.getUsers().put(subAccount2.getId(), subAccount2);

        enterpriseUser.setSubAccountIds(Arrays.asList(subAccount1.getId(), subAccount2.getId()));

        System.out.println("已创建用户: " + dataStore.getUsers().size() + " 个");
        System.out.println("  - 个人用户: individual_user / 123456");
        System.out.println("  - 企业管理员: enterprise_admin / 123456");
        System.out.println("  - 子账号1: sub_account_1 / 123456");
        System.out.println("  - 子账号2: sub_account_2 / 123456");
    }

    private void initializeResources() {
        Resource resource1 = Resource.builder()
                .id(UUID.randomUUID().toString())
                .name("企业级UI设计素材包")
                .type("DESIGN")
                .description("包含500+高质量UI组件，适用于企业级应用开发")
                .price(new BigDecimal("99.00"))
                .authorizationScope("PERSONAL")
                .maxDownloadCount(3)
                .validityDays(30)
                .filePath("/resources/ui-design-pack.zip")
                .originalFileName("ui-design-pack.zip")
                .fileSize("125MB")
                .fileType("ZIP")
                .isActive(true)
                .isSuspended(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        dataStore.getResources().put(resource1.getId(), resource1);

        Resource resource2 = Resource.builder()
                .id(UUID.randomUUID().toString())
                .name("电商平台完整模板")
                .type("TEMPLATE")
                .description("完整的电商平台前端模板，包含PC和移动端适配")
                .price(new BigDecimal("199.00"))
                .authorizationScope("ENTERPRISE")
                .maxDownloadCount(10)
                .validityDays(90)
                .filePath("/resources/ecommerce-template.zip")
                .originalFileName("ecommerce-template.zip")
                .fileSize("89MB")
                .fileType("ZIP")
                .isActive(true)
                .isSuspended(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        dataStore.getResources().put(resource2.getId(), resource2);

        Resource resource3 = Resource.builder()
                .id(UUID.randomUUID().toString())
                .name("数据可视化图表库")
                .type("LIBRARY")
                .description("基于ECharts封装的高级数据可视化组件库")
                .price(new BigDecimal("299.00"))
                .authorizationScope("PERSONAL")
                .maxDownloadCount(5)
                .validityDays(365)
                .filePath("/resources/charts-library.zip")
                .originalFileName("charts-library.zip")
                .fileSize("45MB")
                .fileType("ZIP")
                .isActive(true)
                .isSuspended(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        dataStore.getResources().put(resource3.getId(), resource3);

        Resource resource4 = Resource.builder()
                .id(UUID.randomUUID().toString())
                .name("AI图像处理工具")
                .type("TOOL")
                .description("基于AI的图像处理命令行工具，支持批量处理")
                .price(new BigDecimal("499.00"))
                .authorizationScope("ENTERPRISE")
                .maxDownloadCount(20)
                .validityDays(365)
                .filePath("/resources/ai-image-tool.zip")
                .originalFileName("ai-image-tool.zip")
                .fileSize("210MB")
                .fileType("ZIP")
                .isActive(true)
                .isSuspended(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        dataStore.getResources().put(resource4.getId(), resource4);

        System.out.println("已创建资源: " + dataStore.getResources().size() + " 个");
        dataStore.getResourceList().forEach(r -> 
            System.out.println("  - " + r.getName() + " (¥" + r.getPrice() + ")")
        );
    }
}
