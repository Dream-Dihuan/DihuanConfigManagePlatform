package com.dihuan.dihuan_config_manage_platform_model.enums.scope;

import lombok.Getter;

/**
 * 项目场景使用的权限项代码（权限项对象类型为应用，见 {@code item_type=application}）。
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
