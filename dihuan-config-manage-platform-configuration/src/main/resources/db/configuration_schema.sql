-- 配置管理：主表与变更历史（主键采用雪花 ID，由应用分配，不使用 AUTO_INCREMENT）
-- 执行前请确认目标库字符集为 utf8mb4

CREATE TABLE IF NOT EXISTS `configuration_info` (
    `id` BIGINT NOT NULL COMMENT '配置ID（雪花ID）',
    `name` VARCHAR(50) NOT NULL COMMENT '配置名称',
    `code` VARCHAR(50) NOT NULL COMMENT '配置代码',
    `description` VARCHAR(255) NOT NULL COMMENT '配置说明',
    `type` INTEGER NOT NULL COMMENT '配置类别（0-默认类型/1-json类型/2-yaml类型）',
    `content` TEXT COMMENT '配置内容',
    `environment` INTEGER NOT NULL DEFAULT 0 COMMENT '配置环境（0-默认/1-开发环境/2-测试环境/3-生产环境）',
    `creator_id` BIGINT NOT NULL COMMENT '配置创建者ID',
    `version` BIGINT NOT NULL COMMENT '版本时间戳（毫秒，Unix epoch，创建/修改时写入，供客户端判断配置是否更新）',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `configuration_history` (
    `id` BIGINT NOT NULL COMMENT '配置变更记录ID（雪花ID）',
    `configuration_id` BIGINT NOT NULL COMMENT '配置ID',
    `description` VARCHAR(255) NOT NULL COMMENT '变更说明',
    `name` VARCHAR(50) NOT NULL COMMENT '变更后配置名称',
    `code` VARCHAR(50) NOT NULL COMMENT '变更后配置代码',
    `type` INTEGER NOT NULL COMMENT '变更后配置类别（0-默认类型/1-json类型/2-yaml类型）',
    `content` TEXT COMMENT '变更后配置内容',
    `environment` INTEGER NOT NULL DEFAULT 0 COMMENT '变更后配置环境（0-默认/1-开发环境/2-测试环境/3-生产环境）',
    `create_time` TIMESTAMP NOT NULL COMMENT '历史记录创建/变更时间',
    `operate_user_id` BIGINT NOT NULL COMMENT '操作用户',
    `version` BIGINT NOT NULL COMMENT '版本时间戳（毫秒，Unix epoch，与当次变更写入主表 version 一致）',
    PRIMARY KEY (`id`),
    KEY `idx_configuration_history_configuration_id` (`configuration_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE `configuration_history`
    ADD CONSTRAINT `fk_configuration_history_configuration`
    FOREIGN KEY (`configuration_id`) REFERENCES `configuration_info` (`id`)
    ON UPDATE NO ACTION ON DELETE NO ACTION;
