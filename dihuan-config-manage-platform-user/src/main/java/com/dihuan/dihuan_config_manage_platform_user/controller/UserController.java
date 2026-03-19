package com.dihuan.dihuan_config_manage_platform_user.controller;


import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.LoginUserDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.RegisterUserDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.DeleteAccountDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.ResetPasswordDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.UpdateUserDto;
import com.dihuan.dihuan_config_manage_platform_model.entity.user.User;
import com.dihuan.dihuan_config_manage_platform_model.vo.user.AvatarUrlVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.user.UserInfoVo;
import com.dihuan.dihuan_config_manage_platform_user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户管理
 * @author 迪幻
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理", description = "用户相关接口")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户注册")
    public Result<User> addUser(@RequestBody RegisterUserDto registerUserDto) {
        logger.info("【用户注册】,传入参数:{}", registerUserDto);
        userService.registerUser(registerUserDto);
        return Result.success();
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "校验账号密码，登录成功后返回 token 信息")
    public Result<SaResult> login(@RequestBody LoginUserDto loginUserDto) {
        logger.info("【用户登录】,传入参数:{}", loginUserDto);
        SaResult tokenInfo = userService.login(loginUserDto);
        return Result.success(tokenInfo);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "退出当前登录状态，token 立即失效")
    public Result<Void> logout() {
        logger.info("【用户登出】,用户:{}登出", StpUtil.getLoginId());
        userService.logout();
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取当前登录用户信息", description = "获取当前登录用户信息")
    public Result<UserInfoVo> getUserInfo() {
        logger.info("【获取当前登录用户信息】,用户:{}", StpUtil.getLoginId());
        return Result.success(userService.getUserInfo());
    }

    /**
     * 更新当前用户信息（昵称、手机号、签名，仅更新传入的非空字段）
     */
    @PostMapping("/update")
    @Operation(summary = "更新用户信息", description = "更新当前用户昵称、手机号、签名；仅更新 DTO 中非空字段")
    public Result<Void> updateUserInfo(@RequestBody UpdateUserDto updateUserDto) {
        logger.info("【更新用户信息】,用户:{}", StpUtil.getLoginId());
        userService.updateUserInfo(updateUserDto);
        return Result.success();
    }

    /**
     * 上传当前用户头像（MinIO），并更新 user.avatar_url
     */
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传头像", description = "multipart 字段名 file；JPG/PNG/GIF/WebP，最大 2MB")
    public Result<AvatarUrlVo> uploadAvatar(@RequestPart("file") MultipartFile file) {
        logger.info("【上传头像】,用户:{}", StpUtil.getLoginId());
        return Result.success(userService.uploadAvatar(file));
    }

    /**
     * 按库中 avatar_url 删除 MinIO 对象并清空 avatar_url
     */
    @DeleteMapping("/avatar")
    @Operation(summary = "删除头像", description = "根据当前用户表中头像地址删除 MinIO 文件并清空字段")
    public Result<Void> deleteAvatar() {
        logger.info("【删除头像】,用户:{}", StpUtil.getLoginId());
        userService.deleteAvatar();
        return Result.success();
    }

    /**
     * 通过邮箱验证码修改密码（无需登录）
     */
    @PostMapping("/resetPassword")
    @Operation(summary = "修改密码", description = "通过邮箱收到的验证码修改密码，需先调用发送重置密码验证码接口获取验证码")
    public Result<Void> resetPassword(@RequestBody ResetPasswordDto resetPasswordDto) {
        logger.info("【修改密码】邮箱:{}", resetPasswordDto.getEmail());
        userService.resetPassword(resetPasswordDto);
        return Result.success();
    }

    /**
     * 注销账号（需登录，需先调用发送注销验证码接口，再携带验证码提交）
     */
    @PostMapping("/deleteAccount")
    @Operation(summary = "注销账号", description = "校验邮箱验证码后逻辑删除当前账号并登出，需先调用发送注销验证码接口获取验证码")
    public Result<Void> deleteAccount(@RequestBody DeleteAccountDto deleteAccountDto) {
        logger.info("【注销账号】用户:{}", StpUtil.getLoginId());
        userService.deleteAccount(deleteAccountDto);
        return Result.success();
    }
}
