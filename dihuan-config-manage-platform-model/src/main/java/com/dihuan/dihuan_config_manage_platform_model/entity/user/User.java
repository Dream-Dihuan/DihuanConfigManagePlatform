package com.dihuan.dihuan_config_manage_platform_model.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import com.dihuan.dihuan_config_manage_platform_model.enums.user.UserAccountStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 用户实体类
 * 
 * @author system
 * @TableName user
 */
@TableName(value = "user")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户实体")
public class User extends BaseEntity {

    /**
     * 用户ID(雪花ID)
     * 重写父类的id字段，使用雪花ID策略覆盖父类的自增ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "用户ID(雪花ID)")
    private Long id;

    /**
     * 用户名
     */
    @TableField(value = "username")
    @Schema(description = "用户名")
    private String username;

    /**
     * 密码（加密后）
     */
    @TableField(value = "password")
    @Schema(description = "密码（加密后）")
    private String password;

    /**
     * 昵称
     */
    @TableField(value = "nickname")
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 邮箱
     */
    @TableField(value = "email")
    @Schema(description = "邮箱")
    private String email;

    /**
     * 手机号
     */
    @TableField(value = "phone")
    @Schema(description = "手机号")
    private String phone;

    /**
     * 头像地址
     */
    @TableField(value = "avatar_url")
    @Schema(description = "头像地址")
    private String avatarUrl;

    /**
     * 账号状态（0-正常/1-封禁/2-冻结）
     */
    @TableField(value = "status")
    @Schema(description = "账号状态（0-正常/1-封禁/2-冻结）")
    private UserAccountStatusEnum status;

    /**
     * 用户签名（展示用，允许为空）
     */
    @TableField(value = "signature")
    @Schema(description = "用户签名")
    private String signature;
}
