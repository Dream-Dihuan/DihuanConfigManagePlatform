-- 步骤 2：从旧列回填（执行前请确认 001 已执行，且旧列仍存在）
-- 关系 id 使用独立高位段递增，避免与业务雪花相混；生产也可改为由应用批量写入
USE `dihuan_config_manage_platform`;

SET @rrid := 1987770000000000000;

INSERT INTO `resource_relation` (`id`, `parent_id`, `parent_type`, `child_id`, `child_type`, `create_time`, `update_time`, `is_delete`)
SELECT (@rrid := @rrid + 1), p.workspace_id, 1, p.id, 2, p.create_time, p.update_time, p.is_delete
FROM `project_info` p
WHERE NOT EXISTS (
  SELECT 1 FROM `resource_relation` r
  WHERE r.parent_id = p.workspace_id AND r.parent_type = 1 AND r.child_id = p.id AND r.child_type = 2 AND r.is_delete = p.is_delete
);

INSERT INTO `resource_relation` (`id`, `parent_id`, `parent_type`, `child_id`, `child_type`, `create_time`, `update_time`, `is_delete`)
SELECT (@rrid := @rrid + 1), a.project_id, 2, a.id, 3, a.create_time, a.update_time, a.is_delete
FROM `application_info` a
WHERE NOT EXISTS (
  SELECT 1 FROM `resource_relation` r
  WHERE r.parent_id = a.project_id AND r.parent_type = 2 AND r.child_id = a.id AND r.child_type = 3 AND r.is_delete = a.is_delete
);

INSERT INTO `resource_relation` (`id`, `parent_id`, `parent_type`, `child_id`, `child_type`, `create_time`, `update_time`, `is_delete`)
SELECT (@rrid := @rrid + 1), c.scope_id, c.scope_type, c.id, 4, c.create_time, c.update_time, c.is_delete
FROM `configuration_info` c
WHERE NOT EXISTS (
  SELECT 1 FROM `resource_relation` r
  WHERE r.parent_id = c.scope_id AND r.parent_type = c.scope_type AND r.child_id = c.id AND r.child_type = 4 AND r.is_delete = c.is_delete
);
