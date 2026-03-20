# 资源关系表迁移（refactor-hierarchy-relation-table）

面向**已有库**（已存在 `workspace_id` / `project_id` / `scope_id` 等列）。全新环境直接使用根目录 `sql/init.sql` 即可。

按顺序执行：

1. `001_create_resource_relation.sql` — 建表与索引  
2. `002_backfill_resource_relation.sql` — 从旧列回填边（需表内仍有旧列）  
3. 部署使用关系表的应用版本  
4. `003_drop_legacy_columns.sql` — 删除 `project_info.workspace_id`、`application_info.project_id`、`configuration_info.scope_id` / `scope_type`  

**校验建议（步骤 2 之后）**

```sql
SELECT COUNT(*) FROM project_info p WHERE p.is_delete = 0;
-- 应与下列一致（仅统计未删除项目）
SELECT COUNT(*) FROM resource_relation r WHERE r.child_type = 2 AND r.parent_type = 1 AND r.is_delete = 0;
```

应用与回滚策略见 `openspec/changes/refactor-hierarchy-relation-table/design.md`。
