package com.dihuan.dihuan_config_manage_platform_user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.dihuan"})
public class DihuanConfigManagePlatformUserApplication {

    public static void main(String[] args) {
        SpringApplication.run(DihuanConfigManagePlatformUserApplication.class, args);
    }

}
