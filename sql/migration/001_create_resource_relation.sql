-- 步骤 1：新建 resource_relation（在回填前执行）
USE `dihuan_config_manage_platform`;

CREATE TABLE IF NOT EXISTS `resource_relation` (
	`id` BIGINT NOT NULL COMMENT '关系ID（雪花ID）',
	`parent_id` BIGINT NOT NULL COMMENT '所属端资源ID',
	`parent_type` INT NOT NULL COMMENT '所属端类型（1-工作域/2-项目/3-应用/4-配置/5-插件/6-其他）',
	`child_id` BIGINT NOT NULL COMMENT '拥有端资源ID',
	`child_type` INT NOT NULL COMMENT '拥有端类型（同上）',
	`create_time` datetime NOT NULL COMMENT '创建时间',
	`update_time` datetime NOT NULL COMMENT '更新时间',
	`is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '是否删除（0-正常/1-已删除）',
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_id` (`id`) USING BTREE COMMENT 'id唯一索引',
	UNIQUE KEY `uk_parent_child_alive` (`parent_id`, `parent_type`, `child_id`, `child_type`, `is_delete`) USING BTREE COMMENT '同删除状态下父子边唯一',
	KEY `idx_parent` (`parent_type`, `parent_id`),
	KEY `idx_child` (`child_type`, `child_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
