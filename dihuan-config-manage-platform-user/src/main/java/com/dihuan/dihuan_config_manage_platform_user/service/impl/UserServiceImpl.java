package com.dihuan.dihuan_config_manage_platform_user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.dihuan.dihuan_config_manage_platform_model.vo.user.UserInfoVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_common.utils.encryption.EncryptionUtil;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.LoginUserDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.RegisterUserDto;
import com.dihuan.dihuan_config_manage_platform_model.enums.user.UserAccountStatusEnum;
import com.dihuan.dihuan_config_manage_platform_user.service.UserService;
import com.dihuan.dihuan_config_manage_platform_user.mapper.UserMapper;
import com.dihuan.dihuan_config_manage_platform_model.entity.user.User;
import org.springframework.stereotype.Service;

/**
* @author hz25129861
* @description 针对表【user】的数据库操作Service实现
* @createDate 2026-03-13 14:19:26
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{

    Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    /**
     * 用户注册
     * @param registerUserDto
     */
    @Override
    public void registerUser(RegisterUserDto registerUserDto) {
        //默认名称 （幻仔+4位随机数）
        String defaultNickname = "幻仔"+ RandomUtil.randomNumbers(4);
        String defaultAvatar = "https://www.dihuan.com/images/avatar.jpg";

        // 校验参数
        validateUserRegisterDto(registerUserDto);

        // 密码加密
        String encryptedPassword = EncryptionUtil.encrypt(registerUserDto.getPassword());

        User user = User.builder()
                .username(registerUserDto.getUsername())
                .password(encryptedPassword)
                .email(StrUtil.isNotBlank(registerUserDto.getEmail())?registerUserDto.getEmail():null)
                .phone(StrUtil.isNotBlank(registerUserDto.getPhone())?registerUserDto.getPhone():null)
                .status(UserAccountStatusEnum.NORMAL)
                .nickname(defaultNickname)
                .avatarUrl(defaultAvatar)
                .build();
        this.save(user);
        logger.info("【用户注册】,用户注册成功,用户信息:{}", user);
    }

    /**
     * 用户登录：校验账号密码 → 检查账号状态 → sa-token 执行登录 → 返回 token 信息
     */
    @Override
    public SaResult login(LoginUserDto loginUserDto) {
        User user = validateUserLoginDtoAndGetUser(loginUserDto);

        // sa-token 执行登录，登录 ID 使用用户主键
        StpUtil.login(user.getId());
        logger.info("【用户登录】登录成功，userId={}", user.getId());

        return SaResult.data(StpUtil.getTokenInfo());
    }

    /**
     * 当前用户登出
     */
    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public UserInfoVo getUserInfo() {
        // StpUtil.getLoginId() 返回的是 Object 类型，可能是 String 或 Long，需要转换
        Object loginIdObj = StpUtil.getLoginId();
        Long loginId;
        if (loginIdObj instanceof Long) {
            loginId = (Long) loginIdObj;
        } else {
            // 如果是 String 类型（如 "2032511548395864065"），转换为 Long
            loginId = Long.parseLong(loginIdObj.toString());
        }
        User queriedUser = this.getById(loginId);
        logger.info("【获取当前登录用户信息】,用户:{}", loginId);
        UserInfoVo queryResult = UserInfoVo.builder()
                .id(queriedUser.getId())
                .username(queriedUser.getUsername())
                .nickname(queriedUser.getNickname())
                .email(queriedUser.getEmail())
                .phone(queriedUser.getPhone())
                .avatarUrl(queriedUser.getAvatarUrl())
                .build();
        logger.info("【获取当前登录用户信息】,用户信息:{}", queryResult);
        return queryResult;
    }


    /**
     * 登录参数校验
     */
    User validateUserLoginDtoAndGetUser(LoginUserDto loginUserDto){
        if (loginUserDto.getUsername() == null || loginUserDto.getUsername().isBlank()) {
            throw new DihuanException(ResultCodeEnum.FAIL, "用户名不能为空");
        }
        if (loginUserDto.getPassword() == null || loginUserDto.getPassword().isBlank()) {
            throw new DihuanException(ResultCodeEnum.FAIL, "密码不能为空");
        }

        // 查询用户
        User user = this.getOne(new QueryWrapper<User>().eq("username", loginUserDto.getUsername()));
        if (user == null) {
            throw new DihuanException(ResultCodeEnum.FAIL, "用户名或密码错误");
        }

        // 校验密码（与注册时相同的 AES 加密后比对）
        String encryptedPassword = EncryptionUtil.encrypt(loginUserDto.getPassword());
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new DihuanException(ResultCodeEnum.FAIL, "用户名或密码错误");
        }

        // 检查账号状态
        if (UserAccountStatusEnum.BANNED.equals(user.getStatus())) {
            throw new DihuanException(ResultCodeEnum.FAIL, "账号已被封禁，请联系管理员");
        }
        if (UserAccountStatusEnum.FROZEN.equals(user.getStatus())) {
            throw new DihuanException(ResultCodeEnum.FAIL, "账号已被冻结，请联系管理员");
        }
        return user;
    }

    /**
     * 用户注册参数校验
     * @param registerUserDto
     */
    void validateUserRegisterDto(RegisterUserDto registerUserDto){
        // 非空判断
        if(registerUserDto.getUsername() == null){
            throw new DihuanException(ResultCodeEnum.FAIL, "用户名不能为空");
        }
        if(registerUserDto.getPassword() == null){
            throw new DihuanException(ResultCodeEnum.FAIL, "密码不能为空");
        }
        if(registerUserDto.getEmail() == null && registerUserDto.getPhone() == null){
            throw new DihuanException(ResultCodeEnum.FAIL, "手机号和邮箱二选一必填");
        }

        // 非重复判断 逐一判断
        // 判断用户名是否重复
        QueryWrapper<User> sameUsernameQueryWrapper = new QueryWrapper<User>().eq("username", registerUserDto.getUsername());
        boolean existSameUsernameUser = this.getOne(sameUsernameQueryWrapper)!=null;
        if(existSameUsernameUser){
            throw new DihuanException(ResultCodeEnum.FAIL, "用户名已存在");
        }

        // 判断邮箱是否重复
        if(registerUserDto.getEmail() != null){
            QueryWrapper<User> sameEmailQueryWrapper = new QueryWrapper<User>().eq("email", registerUserDto.getEmail());
            boolean existSameEmailUser = this.getOne(sameEmailQueryWrapper)!=null;
            if(existSameEmailUser){
                throw new DihuanException(ResultCodeEnum.FAIL, "邮箱已存在");
            }
        }

        // 判断手机号是否重复
        if(registerUserDto.getPhone() != null){
            QueryWrapper<User> samePhoneQueryWrapper = new QueryWrapper<User>().eq("phone", registerUserDto.getPhone());
            boolean existSamePhoneUser = this.getOne(samePhoneQueryWrapper)!=null;
            if(existSamePhoneUser){
                throw new DihuanException(ResultCodeEnum.FAIL, "手机号已存在");
            }
        }

        // 判断用户名是否符合规则 (长度为6-20位，只能包含字母、数字和下划线)
        if(!registerUserDto.getUsername().matches("^[a-zA-Z0-9_]{6,20}$")){
            throw new DihuanException(ResultCodeEnum.FAIL, "用户名不符合规则，长度为6-20位，只能包含字母、数字和下划线");
        }

        // 密码 6-20位，只能包含字母、数字和特殊字符
        if(!registerUserDto.getPassword().matches("^[a-zA-Z0-9_]{6,20}$")){
            throw new DihuanException(ResultCodeEnum.FAIL, "密码不符合规则，6-20位，只能包含字母、数字和特殊字符");
        }

        // 邮箱 符合规则 (标准邮箱格式：包含@符号和域名)
        if(StrUtil.isNotBlank(registerUserDto.getEmail()) && !registerUserDto.getEmail().matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")){
            throw new DihuanException(ResultCodeEnum.FAIL, "邮箱不符合规则");
        }

        // 手机号 符合规则 (中国手机号：11位数字，以1开头，第二位为3-9)
        if(StrUtil.isNotBlank(registerUserDto.getPhone()) && !registerUserDto.getPhone().matches("^1[3-9]\\d{9}$")){
            throw new DihuanException(ResultCodeEnum.FAIL, "手机号不符合规则，请输入11位有效的中国手机号");
        }

    }
}




