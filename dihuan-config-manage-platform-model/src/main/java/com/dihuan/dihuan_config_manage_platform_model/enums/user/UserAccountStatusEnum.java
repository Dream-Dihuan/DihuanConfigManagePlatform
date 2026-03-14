package com.dihuan.dihuan_config_manage_platform_model.enums.user;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户账号状态枚举
 * 
 * @author system
 */
@Getter
@AllArgsConstructor
public enum UserAccountStatusEnum implements BaseEnum {
    
    /**
     * 正常
     */
    NORMAL(0, "正常"),
    
    /**
     * 封禁
     */
    BANNED(1, "封禁"),
    
    /**
     * 冻结
     */
    FROZEN(2, "冻结"),

    /**
     * 待激活
     */
    PENDING_ACTIVATION(3, "待激活")
    ;
    
    /**
     * 状态码
     * 使用 @EnumValue 注解指定该字段映射到数据库
     */
    @EnumValue
    @JsonValue
    private final Integer code;
    
    /**
     * 状态名称
     */
    private final String name;
    
    @Override
    public Integer getCode() {
        return this.code;
    }
    
    @Override
    public String getName() {
        return this.name;
    }
}

