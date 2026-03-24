package com.dihuan.dihuan_config_manage_platform_model.permission;

import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import lombok.Getter;

/**
 * 权限项唯一来源：业务整型 {@link #code} 与表 {@code scope_member_permission_collection_info.permission_code} 一致。
 * <p>
 * 具体落在哪一类作用域由表字段 {@code scope_id}、{@code scope_type} 表达，本枚举仅声明合法编码与名称，不做作用域归类校验。
 */
@Getter
public enum PermissionItemInfoEnum implements BaseEnum {

    WORKSPACE_VIEW(1, "进入工作域"),
    // WORKSPACE_CREATE — 创建工作域为开放能力，不单列为权限项
    WORKSPACE_UPDATE(3, "修改工作域"),
    WORKSPACE_DELETE(4, "删除工作域"),
    WORKSPACE_CREATE_OBJECT(5, "在工作域下创建对象"),
    WORKSPACE_DELETE_OBJECT(6, "在工作域下删除对象"),

    PROJECT_VIEW(11, "进入项目"),
    // PROJECT_CREATE — 由上级 WORKSPACE_CREATE_OBJECT 覆盖「在工作域下创建项目」
    PROJECT_UPDATE(13, "修改项目"),
    PROJECT_DELETE(14, "删除项目"),
    PROJECT_CREATE_OBJECT(15, "在项目下创建对象"),
    PROJECT_DELETE_OBJECT(16, "在项目下删除对象"),

    APPLICATION_VIEW(21, "进入应用"),
    // APPLICATION_CREATE — 由上级 PROJECT_CREATE_OBJECT 覆盖「在项目下创建应用」
    APPLICATION_UPDATE(23, "修改项目下应用"),
    APPLICATION_DELETE(24, "删除项目下应用"),
    APPLICATION_CREATE_OBJECT(25, "在应用下创建对象"),
    APPLICATION_DELETE_OBJECT(26, "在应用下删除对象"),

    CONFIG_VIEW(31, "查看配置"),
    CONFIG_CREATE(32, "创建配置"),
    CONFIG_UPDATE(33, "修改配置"),
    CONFIG_DELETE(34, "删除配置"),

    INVITE_USER(41, "邀请用户"),
    DELETE_USER(42, "删除用户"),
    ;

    private final Integer code;
    private final String name;

    PermissionItemInfoEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 是否为已登记的权限编码（与 {@link #fromCodeOrNull(Integer)} 非空等价）。
     */
    public static boolean isDefined(Integer bizCode) {
        return fromCodeOrNull(bizCode) != null;
    }

    /**
     * 按业务整型编码解析（与集合表 {@code permission_code} 一致）。
     */
    public static PermissionItemInfoEnum fromCodeOrNull(Integer bizCode) {
        if (bizCode == null) {
            return null;
        }
        for (PermissionItemInfoEnum e : values()) {
            if (e.code.equals(bizCode)) {
                return e;
            }
        }
        return null;
    }
}
