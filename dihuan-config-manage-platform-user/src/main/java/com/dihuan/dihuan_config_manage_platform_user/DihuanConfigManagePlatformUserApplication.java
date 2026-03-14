package com.dihuan.dihuan_config_manage_platform_user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableDiscoveryClient
@EnableAsync
@ComponentScan(basePackages = {"com.dihuan"})
public class DihuanConfigManagePlatformUserApplication {

    public static void main(String[] args) {
        SpringApplication.run(DihuanConfigManagePlatformUserApplication.class, args);
    }

}
