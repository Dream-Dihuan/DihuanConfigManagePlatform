package com.dihuan.dihuan_config_manage_platform_user.service;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.LoginUserDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.RegisterUserDto;
import com.dihuan.dihuan_config_manage_platform_model.entity.user.User;
import com.dihuan.dihuan_config_manage_platform_model.vo.user.UserInfoVo;

/**
* @author 迪幻
* @description 针对用户的业务操作
* @createDate 2026-03-13 14:19:26
*/
public interface UserService extends IService<User> {

    void registerUser(RegisterUserDto registerUserDto);

    /**
     * 用户登录，返回 token 信息
     */
    SaResult login(LoginUserDto loginUserDto);

    /**
     * 当前用户登出
     */
    void logout();

    UserInfoVo getUserInfo();
}
