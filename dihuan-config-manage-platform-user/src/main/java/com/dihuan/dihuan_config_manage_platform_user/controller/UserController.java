package com.dihuan.dihuan_config_manage_platform_user.controller;


import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.LoginUserDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.RegisterUserDto;
import com.dihuan.dihuan_config_manage_platform_model.entity.user.User;
import com.dihuan.dihuan_config_manage_platform_model.vo.user.UserInfoVo;
import com.dihuan.dihuan_config_manage_platform_user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理
 * @author 迪幻
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理", description = "用户相关的CRUD操作")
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
    public Result logout() {
        logger.info("【用户登出】,用户:{}登出", StpUtil.getLoginId());
        userService.logout();
        return Result.success("登出成功");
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
}

