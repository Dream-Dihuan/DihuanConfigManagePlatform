CREATE DATABASE IF NOT EXISTS `dihuan_config_manage_platform` ;

USE `dihuan_config_manage_platform`;

-- 以下建表均带 IF NOT EXISTS：表已存在时跳过创建，可重复执行本脚本
-- user ddl
CREATE TABLE IF NOT EXISTS `user` (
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

-- workspace_info ddl（原 workspace 表，id 为雪花ID，由应用生成）
CREATE TABLE IF NOT EXISTS `workspace_info` (
	`id` BIGINT NOT NULL COMMENT '工作域ID（雪花ID）',
	`name` VARCHAR(50) NOT NULL COMMENT '工作域名称',
	`description` VARCHAR(255) DEFAULT NULL COMMENT '工作域描述',
	`announcement` TEXT COMMENT '工作域公告',
	`logo_url` VARCHAR(100) DEFAULT NULL COMMENT '工作域头像',
	`creator_id` BIGINT NOT NULL COMMENT '工作域创建者ID',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- scope_membership（无外键，scope_id 与 scope_type 逻辑关联 workspace/project/application）
CREATE TABLE IF NOT EXISTS `scope_membership` (
	`id` BIGINT NOT NULL COMMENT '成员关系ID（雪花ID）',
	`scope_id` BIGINT NOT NULL COMMENT '群组ID',
	`scope_type` INT NOT NULL COMMENT '群组类型（1-workspace/2-project/3-application）',
	`user_id` BIGINT NOT NULL COMMENT '用户ID',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- scope_member_permission_collection_info（成员在某 scope 下的具体权限项，无外键）
CREATE TABLE IF NOT EXISTS `scope_member_permission_collection_info` (
	`id` BIGINT NOT NULL COMMENT '成员权限集ID（雪花ID）',
	`scope_id` BIGINT NOT NULL COMMENT '群组ID',
	`scope_type` INT NOT NULL COMMENT '群组类型（1-workspace/2-project/3-application）',
	`user_id` BIGINT NOT NULL COMMENT '用户ID',
	`permission_item_id` BIGINT NOT NULL COMMENT '权限单元ID',
	`permission_value` VARCHAR(255) NOT NULL COMMENT '权限价值内容',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- scope_permission_item_info
CREATE TABLE IF NOT EXISTS `scope_permission_item_info` (
	`id` BIGINT NOT NULL COMMENT '权限单元ID（雪花ID）',
	`item_type` INT NOT NULL COMMENT '权限对象类型（1-workspace/2-project/3-application/4-config）',
	`name` VARCHAR(255) NOT NULL COMMENT '权限名称',
	`code` VARCHAR(255) NOT NULL COMMENT '权限代码',
	`description` VARCHAR(255) DEFAULT NULL COMMENT '权限描述',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- resource_relation（parent 为容器 ScopeTypeEnum：1-工作域/2-项目/3-应用/4-文件夹；child 为 ResourceKindEnum，含 5-配置/6-插件/7-其他等）
CREATE TABLE IF NOT EXISTS `resource_relation` (
	`id` BIGINT NOT NULL COMMENT '关系ID（雪花ID）',
	`parent_id` BIGINT NOT NULL COMMENT '所属端资源ID',
	`parent_type` INT NOT NULL COMMENT '父容器类型 ScopeTypeEnum（1-工作域/2-项目/3-应用/4-文件夹）',
	`child_id` BIGINT NOT NULL COMMENT '拥有端资源ID',
	`child_type` INT NOT NULL COMMENT '子资源种类 ResourceKindEnum（与 Java 枚举码一致）',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引',
	UNIQUE KEY `uk_parent_child_alive` (`parent_id`, `parent_type`, `child_id`, `child_type`, `is_delete`) USING BTREE COMMENT '同删除状态下父子边唯一',
	KEY `idx_parent` (`parent_type`, `parent_id`),
	KEY `idx_child` (`child_type`, `child_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- project_info（归属工作域见 resource_relation：parent=工作域, child=项目）
CREATE TABLE IF NOT EXISTS `project_info` (
	`id` BIGINT NOT NULL COMMENT '项目ID（雪花ID）',
	`name` VARCHAR(50) NOT NULL COMMENT '项目名称',
	`description` VARCHAR(255) DEFAULT NULL COMMENT '项目描述',
	`announcement` TEXT COMMENT '项目公告',
	`logo_url` VARCHAR(100) DEFAULT NULL COMMENT '项目LOGO',
	`create_id` BIGINT NOT NULL COMMENT '工程创建者ID',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- application_info（归属项目见 resource_relation：parent=项目, child=应用）
CREATE TABLE IF NOT EXISTS `application_info` (
	`id` BIGINT NOT NULL COMMENT '应用ID（雪花ID）',
	`name` VARCHAR(50) NOT NULL COMMENT '应用名称',
	`description` VARCHAR(255) DEFAULT NULL COMMENT '应用描述',
	`announcement` TEXT COMMENT '应用公告',
	`logo_url` VARCHAR(100) DEFAULT NULL COMMENT '应用LOGO',
	`create_id` BIGINT NOT NULL COMMENT '应用创建者ID',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- folder_info（资源树文件夹；父容器链见 resource_relation，parent_type 可为工作域/项目/应用/文件夹）
CREATE TABLE IF NOT EXISTS `folder_info` (
	`id` BIGINT NOT NULL COMMENT '文件夹ID（雪花ID）',
	`name` VARCHAR(100) NOT NULL COMMENT '文件夹名称',
	`description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
	`create_id` BIGINT NOT NULL COMMENT '创建者用户ID',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 项目对象权限（item_type=2），可在工作域 scope 下授予（code 与 Java 枚举 WorkspacePermissionCode 一致）
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000001, 2, '查看项目', 'workspace.project.view', '进入并查看工作域下项目列表', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'workspace.project.view' AND i.`item_type` = 2 AND i.`is_delete` = 0 LIMIT 1);
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000002, 2, '创建项目', 'workspace.project.create', '在工作域下新建项目', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'workspace.project.create' AND i.`item_type` = 2 AND i.`is_delete` = 0 LIMIT 1);
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000003, 2, '编辑项目', 'workspace.project.update', '修改工作域下项目信息', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'workspace.project.update' AND i.`item_type` = 2 AND i.`is_delete` = 0 LIMIT 1);
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000004, 2, '删除项目', 'workspace.project.delete', '删除工作域下项目', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'workspace.project.delete' AND i.`item_type` = 2 AND i.`is_delete` = 0 LIMIT 1);

-- 应用对象权限（item_type=3），可在项目 scope 下授予（code 与 Java 枚举 ProjectPermissionCode 一致）
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000021, 3, '查看应用', 'project.application.view', '查看项目下应用列表', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'project.application.view' AND i.`item_type` = 3 AND i.`is_delete` = 0 LIMIT 1);
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000022, 3, '创建应用', 'project.application.create', '在项目下新建应用', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'project.application.create' AND i.`item_type` = 3 AND i.`is_delete` = 0 LIMIT 1);
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000023, 3, '编辑应用', 'project.application.update', '修改项目下应用信息', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'project.application.update' AND i.`item_type` = 3 AND i.`is_delete` = 0 LIMIT 1);
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000024, 3, '删除应用', 'project.application.delete', '删除项目下应用', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'project.application.delete' AND i.`item_type` = 3 AND i.`is_delete` = 0 LIMIT 1);

-- 配置对象权限（item_type=4），可在 workspace / project / application 任意 scope 下授予
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000041, 4, '查看配置', 'config.view', '查看配置内容', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'config.view' AND i.`item_type` = 4 AND i.`is_delete` = 0 LIMIT 1);
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000042, 4, '创建配置', 'config.create', '创建配置', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'config.create' AND i.`item_type` = 4 AND i.`is_delete` = 0 LIMIT 1);
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000043, 4, '编辑配置', 'config.update', '更新配置', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'config.update' AND i.`item_type` = 4 AND i.`is_delete` = 0 LIMIT 1);
INSERT INTO `scope_permission_item_info` (`id`, `item_type`, `name`, `code`, `description`, `create_time`, `update_time`, `is_delete`)
SELECT 1988880000000000044, 4, '删除配置', 'config.delete', '删除配置', NOW(), NOW(), 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `scope_permission_item_info` i WHERE i.`code` = 'config.delete' AND i.`item_type` = 4 AND i.`is_delete` = 0 LIMIT 1);

-- configuration_info（配置主表；挂载 workspace/project/application 见 resource_relation：parent 为群组 scope_type，child_type=5 配置）
CREATE TABLE IF NOT EXISTS `configuration_info` (
	`id` BIGINT NOT NULL COMMENT '配置ID（雪花ID）',
	`name` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置名称',
	`code` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置代码',
	`description` VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置说明',
	`type` INT NOT NULL COMMENT '配置类别（0-默认类型/1-json类型/2-yaml类型）',
	`content` TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '配置内容',
	`environment` INT NOT NULL DEFAULT 0 COMMENT '配置环境（0-默认/1-开发环境/2-测试环境/3-生产环境）',
	`creator_id` BIGINT NOT NULL COMMENT '配置创建者ID',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- configuration_history（配置变更历史，逻辑关联 configuration_info；无外键）
CREATE TABLE IF NOT EXISTS `configuration_history` (
	`id` BIGINT NOT NULL COMMENT '配置变更记录ID（雪花ID）',
	`configuration_id` BIGINT NOT NULL COMMENT '配置ID（雪花ID）',
	`description` VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '变更说明',
	`name` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '变更后配置名称',
	`code` VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '变更后配置代码',
	`type` INT NOT NULL COMMENT '变更后配置类别（0-默认类型/1-json类型/2-yaml类型）',
	`content` TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '变更后配置内容',
	`environment` INT NOT NULL DEFAULT 0 COMMENT '变更后配置环境（0-默认/1-开发环境/2-测试环境/3-生产环境）',
	`operate_user_id` BIGINT NOT NULL COMMENT '操作用户ID',
	`create_time` datetime NOT NULL COMMENT '历史记录创建时间',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;