-- 步骤 4：应用已切换读写到 resource_relation 后执行（不可逆，请先备份）
USE `dihuan_config_manage_platform`;

ALTER TABLE `project_info` DROP COLUMN `workspace_id`;
ALTER TABLE `application_info` DROP COLUMN `project_id`;
ALTER TABLE `configuration_info` DROP COLUMN `scope_id`;
ALTER TABLE `configuration_info` DROP COLUMN `scope_type`;
