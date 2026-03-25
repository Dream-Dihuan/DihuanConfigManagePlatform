package com.dihuan.dihuan_config_manage_platform_permission;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {
        "com.dihuan.dihuan_config_manage_platform_permission",
        "com.dihuan.dihuan_config_manage_platform_common"
})
@MapperScan("com.dihuan.dihuan_config_manage_platform_permission.mapper")
public class DihuanConfigManagePlatformPermissionApplication {

    public static void main(String[] args) {
        SpringApplication.run(DihuanConfigManagePlatformPermissionApplication.class, args);
    }
}
