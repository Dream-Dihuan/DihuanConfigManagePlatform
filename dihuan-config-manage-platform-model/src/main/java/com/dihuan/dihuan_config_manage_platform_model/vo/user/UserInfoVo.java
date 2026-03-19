package com.dihuan.dihuan_config_manage_platform_model.vo.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.dihuan.dihuan_config_manage_platform_model.enums.user.UserAccountStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserInfoVo {
    /**
     * 用户ID(雪花ID)
     * 重写父类的id字段，使用雪花ID策略覆盖父类的自增ID
     */
    @Schema(description = "用户ID(雪花ID)")
    private Long id;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;


    /**
     * 昵称
     */
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 邮箱
     */
    @Schema(description = "邮箱")
    private String email;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    private String phone;

    /**
     * 头像地址
     */
    @Schema(description = "头像地址")
    private String avatarUrl;

    /**
     * 用户签名
     */
    @Schema(description = "用户签名")
    private String signature;
}
