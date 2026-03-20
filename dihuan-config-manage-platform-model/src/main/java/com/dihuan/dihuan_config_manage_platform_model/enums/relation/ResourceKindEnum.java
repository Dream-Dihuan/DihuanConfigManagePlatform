package com.dihuan.dihuan_config_manage_platform_model.enums.relation;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 资源种类 / {@code resource_relation.child_type}（子端可为任意资源种类）。
 * 与 {@link ScopeTypeEnum} 对齐的项（工作域/项目/应用/文件夹）其 code 与展示名由后者提供。
 * {@code resource_relation.parent_type} 仅允许 {@link ScopeTypeEnum}，不得使用配置/插件/其他等纯子项编码。
 *
 * @author 迪幻
 */
@Getter
public enum ResourceKindEnum implements BaseEnum {

    WORKSPACE(ScopeTypeEnum.WORKSPACE),
    PROJECT(ScopeTypeEnum.PROJECT),
    APPLICATION(ScopeTypeEnum.APPLICATION),
    FOLDER(ScopeTypeEnum.FOLDER),
    CONFIGURATION(5, "配置"),
    PLUGIN(6, "插件"),
    OTHER(7, "其他");

    /**
     * {@code null} 表示未传入；不存在或为 0 的编码返回 {@code null}。
     * 子项查询中 {@code childType=0} 表示「不限定」由业务层单独处理，不依赖本方法。
     */
    /**
     * JSON / API：{@code null}、{@code 0} 表示未限定；其它须为已定义编码，否则抛异常。
     */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ResourceKindEnum fromCode(Integer code) {
        if (code == null || code == 0) {
            return null;
        }
        for (ResourceKindEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Unknown resource kind code: " + code);
    }

    /** 宽松解析（库表、兼容逻辑）；未知或非正编码返回 {@code null}。 */
    public static ResourceKindEnum fromCodeOrNull(Integer code) {
        if (code == null || code == 0) {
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
     * 若本类型与 {@link ScopeTypeEnum} 对齐（含文件夹），则返回对应作用域/父容器类型；否则返回 null。
     */
    public ScopeTypeEnum toScopeTypeOrNull() {
        return scopeTypeOrNull;
    }

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String name;

    /** 与 {@link ScopeTypeEnum} 对齐的项（含文件夹）非空，配置/插件/其它为 null。 */
    private final ScopeTypeEnum scopeTypeOrNull;

    ResourceKindEnum(ScopeTypeEnum scopeType) {
        this.code = scopeType.getCode();
        this.name = scopeType.getName();
        this.scopeTypeOrNull = scopeType;
    }

    ResourceKindEnum(int code, String name) {
        this.code = code;
        this.name = name;
        this.scopeTypeOrNull = null;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getName() {
        return name;
    }
}
