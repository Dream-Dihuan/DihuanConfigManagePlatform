package com.dihuan.dihuan_config_manage_platform_model.enums.scope;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 与「作用域 / 父容器」相关的整型编码共用本枚举，但不同表允许的取值子集不同：
 * <ul>
 *   <li>{@code scope_membership}、{@code scope_member_permission_collection_info}
 *   等表中的 {@code scope_type}：<b>仅 1～3</b>（工作域 / 项目 / 应用），<b>不会出现 4</b>。</li>
 *   <li>权限项由 {@link com.dihuan.dihuan_config_manage_platform_model.permission.PermissionItemInfoEnum} 定义；成员授权见 {@code scope_member_permission_collection_info.permission_code}。</li>
 *   <li>{@code resource_relation.parent_type}：允许 1～4，其中 4 表示文件夹容器（非权限作用域）。</li>
 * </ul>
 * {@link com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum} 中与 1～4 对齐的项其 code 与展示名由此提供。
 *
 * @author 迪幻
 */
@Getter
@AllArgsConstructor
public enum ScopeTypeEnum implements BaseEnum {

    WORKSPACE(1, "工作域"),
    PROJECT(2, "项目"),
    APPLICATION(3, "应用"),
    FOLDER(4, "文件夹");

    /**
     * API 等场景：未知编码返回 {@code null}，不抛异常。
     */
    public static ScopeTypeEnum fromCodeOrNull(Integer code) {
        if (code == null) {
            return null;
        }
        for (ScopeTypeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        return null;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ScopeTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        if (code == 0) {
            throw new IllegalArgumentException("scope type code must not be 0");
        }
        ScopeTypeEnum e = fromCodeOrNull(code);
        if (e == null) {
            throw new IllegalArgumentException("Unknown scope type code: " + code);
        }
        return e;
    }

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String name;

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getName() {
        return name;
    }
}
