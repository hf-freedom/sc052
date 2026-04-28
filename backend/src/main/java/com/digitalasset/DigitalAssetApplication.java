package com.digitalasset;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DigitalAssetApplication {

    public static void main(String[] args) {
        SpringApplication.run(DigitalAssetApplication.class, args);
        System.out.println("==========================================");
        System.out.println("  数字资产授权系统启动成功!");
        System.out.println("  后端端口: 8001");
        System.out.println("  API文档: http://localhost:8001");
        System.out.println("==========================================");
    }
}
