package com.dihuan.dihuan_config_manage_platform_model.enums.relation;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 资源关系端点类型（与 {@code resource_relation.parent_type} / {@code child_type} 一致）。
 * 前三种与 {@link ScopeTypeEnum} 编码一致：1-工作域 / 2-项目 / 3-应用。
 *
 * @author 迪幻
 */
@Getter
@AllArgsConstructor
public enum ResourceKindEnum implements BaseEnum {

    WORKSPACE(1, "工作域"),
    PROJECT(2, "项目"),
    APPLICATION(3, "应用"),
    CONFIGURATION(4, "配置"),
    PLUGIN(5, "插件"),
    OTHER(6, "其他");

    /**
     * {@code null} 表示未传入；不存在或为 0 的编码返回 {@code null}。
     * 子项查询中 {@code childType=0} 表示「不限定」由业务层单独处理，不依赖本方法。
     */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ResourceKindEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ResourceKindEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        return null;
    }

    /**
     * 与 {@link ScopeTypeEnum} 同码值时返回对应枚举，否则返回 null。
     */
    public static ResourceKindEnum fromScopeType(ScopeTypeEnum scopeType) {
        if (scopeType == null) {
            return null;
        }
        return fromCode(scopeType.getCode());
    }

    /**
     * 若本类型属于 workspace/project/application 三态，则转为 {@link ScopeTypeEnum}；否则返回 null。
     */
    public ScopeTypeEnum toScopeTypeOrNull() {
        return switch (this) {
            case WORKSPACE -> ScopeTypeEnum.WORKSPACE;
            case PROJECT -> ScopeTypeEnum.PROJECT;
            case APPLICATION -> ScopeTypeEnum.APPLICATION;
            default -> null;
        };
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
