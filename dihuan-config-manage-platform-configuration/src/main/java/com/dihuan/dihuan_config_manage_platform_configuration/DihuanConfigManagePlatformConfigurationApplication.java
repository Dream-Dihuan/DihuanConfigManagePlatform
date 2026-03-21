package com.dihuan.dihuan_config_manage_platform_configuration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableDiscoveryClient
@EnableAsync
@ComponentScan(basePackages = {"com.dihuan"})
public class DihuanConfigManagePlatformConfigurationApplication {

    public static void main(String[] args) {
        SpringApplication.run(DihuanConfigManagePlatformConfigurationApplication.class, args);
    }

}
