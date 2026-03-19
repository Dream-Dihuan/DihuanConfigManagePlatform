package com.dihuan.dihuan_config_manage_platform_user.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_user.service.UserEmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

/**
 * 用户邮件验证码：注册验证码、重置密码验证码，验证码存 Redis，邮件异步发送。
 * 仅在配置了 spring.mail.host 时生效（如使用 application-local.yml 并激活 local profile）。
 *
 * @author 迪幻
 */
@RestController
@RequestMapping("/api/user/email")
@Tag(name = "用户邮件验证码", description = "发送注册/重置密码邮件验证码，验证码存 Redis")
@ConditionalOnProperty(prefix = "spring.mail", name = "host")
public class UserEmailController {

    private static final Logger logger = LoggerFactory.getLogger(UserEmailController.class);

    @Autowired
    private UserEmailService userEmailService;

    @PostMapping("/registerCode")
    @Operation(summary = "发送注册验证码", description = "向邮箱发送注册验证码，验证码存入 Redis，返回 verificationKey 供注册时携带")
    public Result<String> sendRegisterCode(
            @Parameter(description = "邮箱", required = true) @RequestParam String email) {
        logger.info("【发送注册验证码】email={}", email);
        String verificationKey = userEmailService.sendRegisterCode(email);
        return Result.success(verificationKey);
    }

    @PostMapping("/resetPasswordCode")
    @Operation(summary = "发送重置密码验证码", description = "向已注册邮箱发送重置密码验证码，验证码存入 Redis，返回 verificationKey")
    public Result<String> sendResetPasswordCode(@Parameter(description = "邮箱", required = true) @RequestParam String email) {
        logger.info("【发送重置密码验证码】email={}", email);
        String verificationKey = userEmailService.sendResetPasswordCode(email);
        return Result.success(verificationKey);
    }

    @PostMapping("/deleteAccountCode")
    @Operation(summary = "发送注销账号验证码", description = "向当前登录用户绑定邮箱发送注销账号验证码（需登录），验证码存入 Redis，返回 verificationKey")
    public Result<String> sendDeleteAccountCode() {
        logger.info("【发送注销账号验证码】");
        String verificationKey = userEmailService.sendDeleteAccountCode();
        return Result.success(verificationKey);
    }
}
