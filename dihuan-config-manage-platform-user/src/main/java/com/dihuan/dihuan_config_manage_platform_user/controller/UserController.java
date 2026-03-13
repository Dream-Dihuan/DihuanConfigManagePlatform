package com.dihuan.dihuan_config_manage_platform_user.controller;


import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.RegisterUserDto;
import com.dihuan.dihuan_config_manage_platform_model.entity.user.User;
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
     * 新增用户
     */
    @PostMapping("/register")
    @Operation(summary = "新增用户", description = "创建一个新用户，账号和密码必填，手机号和邮箱二选一必填")
    public Result<User> addUser(@RequestBody RegisterUserDto registerUserDto) {
        logger.info("【用户注册】,传入参数:{}", registerUserDto);
        userService.registerUser(registerUserDto);
        return Result.success();
    }


}

