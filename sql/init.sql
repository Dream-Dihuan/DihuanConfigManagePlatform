CREATE DATABASE IF NOT EXISTS `dihuan_config_manage_platform` ;

USE `dihuan_config_manage_platform`;

-- user ddl
CREATE TABLE `user` (
                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID(雪花ID)',
                        `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
                        `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码（加密后）',
                        `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '昵称',
                        `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '邮箱',
                        `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
                        `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像地址',
                        `signature` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户签名',
                        `status` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '账号状态（0-正常/1-封禁/2-冻结）',
                        `create_time` datetime NOT NULL COMMENT '账号创建时间',
                        `update_time` datetime NOT NULL COMMENT '账号信息更新时间',
                        `is_delete` tinyint(1) unsigned zerofill NOT NULL DEFAULT '0' COMMENT '是否被删除或注销（0-正常/1-删除注销）',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引',
                        UNIQUE KEY `uk_username` (`username`) USING BTREE COMMENT '用户名唯一索引',
                        UNIQUE KEY `uk_email` (`email`) USING BTREE COMMENT '电子邮箱唯一索引',
                        UNIQUE KEY `uk_phone` (`phone`) USING BTREE COMMENT '电话号码唯一索引'
) ENGINE=InnoDB AUTO_INCREMENT=2032753002351415299 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- workspace ddl（id 为雪花ID，由应用生成）
CREATE TABLE IF NOT EXISTS `workspace` (
	`id` BIGINT NOT NULL COMMENT '工作域ID（雪花ID）',
	`name` VARCHAR(50) NOT NULL COMMENT '工作域名称',
	`description` VARCHAR(255) DEFAULT NULL COMMENT '工作域描述',
	`announcement` TEXT COMMENT '工作域公告',
	`logo_url` VARCHAR(100) DEFAULT NULL COMMENT '工作域 Logo 地址',
	`creator_id` BIGINT NOT NULL COMMENT '工作域创建者ID',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;