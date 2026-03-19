package com.dihuan.dihuan_config_manage_platform_user.service;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.LoginUserDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.RegisterUserDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.DeleteAccountDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.ResetPasswordDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.UpdateUserDto;
import com.dihuan.dihuan_config_manage_platform_model.entity.user.User;
import com.dihuan.dihuan_config_manage_platform_model.vo.user.AvatarUrlVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.user.UserInfoVo;
import org.springframework.web.multipart.MultipartFile;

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

    /**
     * 更新当前用户信息（仅更新 DTO 中非空字段，如 signature 等）
     */
    void updateUserInfo(UpdateUserDto updateUserDto);

    /**
     * 当前用户上传头像（MinIO），并更新 avatar_url
     */
    AvatarUrlVo uploadAvatar(MultipartFile file);

    /**
     * 按用户表 avatar_url 删除 MinIO 对象并清空 avatar_url
     */
    void deleteAvatar();

    /**
     * 通过邮箱验证码修改密码（校验验证码、按邮箱查用户、更新密码）
     */
    void resetPassword(ResetPasswordDto resetPasswordDto);

    /**
     * 注销账号：校验邮箱验证码后逻辑删除当前用户并登出
     */
    void deleteAccount(DeleteAccountDto deleteAccountDto);
}
