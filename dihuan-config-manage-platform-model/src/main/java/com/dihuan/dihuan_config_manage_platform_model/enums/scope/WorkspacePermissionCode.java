package com.dihuan.dihuan_config_manage_platform_model.enums.scope;

import lombok.Getter;

/**
 * 工作域维度权限项代码，与表 {@code scope_permission_item_info.code}（且 {@code scope_type=workspace}）对应。
 * <p>
 * 非工作域创建者：是否拥有某项权限由 {@code scope_member_permission_collection_info} 中
 * 对应 {@code permission_item_id} 及 {@code permission_value} 决定。
 * 工作域创建者：默认视为拥有该工作域下全部此类权限（解析逻辑见 {@code WorkspacePermissionHelper}）。
 */
@Getter
public enum WorkspacePermissionCode {

    /** 进入 / 查看工作域下项目（列表、入口等） */
    PROJECT_VIEW("workspace.project.view"),

    /** 在工作域下创建项目 */
    PROJECT_CREATE("workspace.project.create"),

    /** 修改工作域下项目信息（业务上可与项目内权限配合使用） */
    PROJECT_UPDATE("workspace.project.update"),

    /** 删除工作域下项目（业务上可与项目内权限配合使用） */
    PROJECT_DELETE("workspace.project.delete");

    private final String code;

    WorkspacePermissionCode(String code) {
        this.code = code;
    }
}
