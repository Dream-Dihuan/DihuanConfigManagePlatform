package com.dihuan.dihuan_config_manage_platform_model.enums.permission;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PermissionTypeEnum implements BaseEnum {
    WORKSPACE_INFO_UPDATE(1, "工作域信息修改权限"),
    WORKSPACE_OBJECT_CREATE(2, "工作域下创建对象权限"),
    WORKSPACE_OBJECT_DELETE(3, "工作域下删除对象权限"),
    WORKSPACE_MEMBER_INVITE(4, "工作域下邀请成员权限"),
    WORKSPACE_MEMBER_DELETE(5, "工作域下删除成员权限"),

    PROJECT_INFO_UPDATE(11, "项目信息修改权限"),
    PROJECT_OBJECT_CREATE(12, "项目下创建对象权限"),
    PROJECT_OBJECT_DELETE(13, "项目下删除对象权限"),
    PROJECT_MEMBER_INVITE(14, "项目下邀请成员权限"),
    PROJECT_MEMBER_DELETE(15, "项目下删除成员权限"),

    APPLICATION_INFO_UPDATE(21, "应用信息修改权限"),
    APPLICATION_OBJECT_CREATE(22, "应用下创建对象权限"),
    APPLICATION_OBJECT_DELETE(23, "应用下删除对象权限"),
    APPLICATION_MEMBER_INVITE(24, "应用下邀请成员权限"),
    APPLICATION_MEMBER_DELETE(25, "应用下删除成员权限"),

    CONFIGURATION_UPDATE(31, "配置信息修改权限"),
    CONFIGURATION_VIEW(32, "配置查看权限"),
    CONFIGURATION_DELETE(33, "配置删除权限"),

    ;

    public static PermissionTypeEnum fromCodeOrNull(Integer code) {
        if (code == null) {
            return null;
        }
        for (PermissionTypeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        return null;
    }

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String name;

    PermissionTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getName() {
        return this.name;
    }
}
