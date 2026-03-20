package com.dihuan.dihuan_config_manage_platform_model.enums.scope;

import lombok.Getter;

/**
 * 项目维度权限项代码，与表 {@code scope_permission_item_info.code}（且 {@code scope_type=project}）对应。
 * <p>
 * 非项目创建者：由 {@code scope_member_permission_collection_info} 判定；项目创建者默认拥有全部（见 {@code ProjectPermissionHelper}）。
 */
@Getter
public enum ProjectPermissionCode {

    /** 查看项目下应用（列表等） */
    APPLICATION_VIEW("project.application.view"),

    /** 在项目下创建应用 */
    APPLICATION_CREATE("project.application.create"),

    /** 编辑项目下应用信息 */
    APPLICATION_UPDATE("project.application.update"),

    /** 删除项目下应用 */
    APPLICATION_DELETE("project.application.delete");

    private final String code;

    ProjectPermissionCode(String code) {
        this.code = code;
    }
}
