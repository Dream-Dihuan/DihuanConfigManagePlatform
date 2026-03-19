package com.dihuan.dihuan_config_manage_platform_user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.dihuan.dihuan_config_manage_platform_model.vo.user.AvatarUrlVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.user.UserInfoVo;
import com.dihuan.dihuan_config_manage_platform_user.service.MinioService;
import io.minio.errors.ErrorResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_common.utils.email.EmailConstantEnum;
import com.dihuan.dihuan_config_manage_platform_common.utils.email.EmailVerificationUtils;
import com.dihuan.dihuan_config_manage_platform_common.utils.encryption.EncryptionUtil;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.LoginUserDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.RegisterUserDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.DeleteAccountDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.ResetPasswordDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.user.UpdateUserDto;
import com.dihuan.dihuan_config_manage_platform_model.enums.user.UserAccountStatusEnum;
import com.dihuan.dihuan_config_manage_platform_user.service.UserService;
import com.dihuan.dihuan_config_manage_platform_user.mapper.UserMapper;
import com.dihuan.dihuan_config_manage_platform_model.entity.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Set;
import java.util.UUID;

/**
* @author hz25129861
* @description 针对表【user】的数据库操作Service实现
* @createDate 2026-03-13 14:19:26
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{

    Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);


    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private MinioService minioService;

    private static final long MAX_AVATAR_SIZE = 2 * 1024 * 1024;
    private static final Set<String> ALLOWED_AVATAR_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp");

    /**
     * 用户注册
     * @param registerUserDto
     */
    @Override
    public void registerUser(RegisterUserDto registerUserDto) {
        //默认名称 （幻仔+4位随机数）
        String defaultNickname = "幻仔"+ RandomUtil.randomNumbers(4);

        // 校验参数
        validateUserRegisterDto(registerUserDto);

        // 密码加密
        String encryptedPassword = EncryptionUtil.encrypt(registerUserDto.getPassword());

        User user = User.builder()
                .username(registerUserDto.getUsername())
                .password(encryptedPassword)
                .email(StrUtil.isNotBlank(registerUserDto.getEmail())?registerUserDto.getEmail():null)
                .status(UserAccountStatusEnum.NORMAL)
                .nickname(defaultNickname)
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
                .signature(queriedUser.getSignature())
                .build();
        logger.info("【获取当前登录用户信息】,用户信息:{}", queryResult);
        return queryResult;
    }

    @Override
    public void updateUserInfo(UpdateUserDto updateUserDto) {
        if (updateUserDto == null) {
            return;
        }
        Long userId = parseLoginId();
        User user = this.getById(userId);
        if (user == null) {
            throw new DihuanException(ResultCodeEnum.NOT_LOGIN);
        }
        LambdaUpdateWrapper<User> uw = new LambdaUpdateWrapper<User>().eq(User::getId, userId);
        boolean needUpdate = false;
        if (updateUserDto.getNickname() != null) {
            String nickname = updateUserDto.getNickname().trim();
            if (nickname.length() > 50) {
                nickname = nickname.substring(0, 50);
            }
            uw.set(User::getNickname, nickname.isEmpty() ? null : nickname);
            needUpdate = true;
        }
        if (updateUserDto.getPhone() != null) {
            String phone = updateUserDto.getPhone().trim();
            if (phone.length() > 255) {
                phone = phone.substring(0, 255);
            }
            uw.set(User::getPhone, phone.isEmpty() ? null : phone);
            needUpdate = true;
        }
        if (updateUserDto.getSignature() != null) {
            String sig = updateUserDto.getSignature();
            if (sig.length() > 255) {
                sig = sig.substring(0, 255);
            }
            uw.set(User::getSignature, sig.isEmpty() ? null : sig);
            needUpdate = true;
        }
        if (needUpdate) {
            this.update(uw);
            logger.info("【更新用户信息】userId={}", userId);
        }
    }

    @Override
    public AvatarUrlVo uploadAvatar(MultipartFile file) {
        StpUtil.checkLogin();
        Long userId = parseLoginId();
        if (file == null || file.isEmpty()) {
            throw new DihuanException(ResultCodeEnum.AVATAR_FILE_EMPTY);
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new DihuanException(ResultCodeEnum.AVATAR_FILE_TOO_LARGE);
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_AVATAR_TYPES.contains(contentType.toLowerCase())) {
            throw new DihuanException(ResultCodeEnum.AVATAR_FILE_TYPE_NOT_SUPPORTED);
        }

        User user = this.getById(userId);
        if (user == null) {
            throw new DihuanException(ResultCodeEnum.NOT_LOGIN);
        }

        // 先删 MinIO 中该用户已有头像（按前缀），再上传新文件
        minioService.removeAllUserAvatarObjectsBeforeUpload(userId);

        String safeName = sanitizeAvatarFilename(file.getOriginalFilename());
        String objectKey = MinioService.AVATAR_OBJECT_PREFIX + userId + "_"
                + UUID.randomUUID().toString().replace("-", "") + "_" + safeName;

        try (InputStream in = file.getInputStream()) {
            String url = minioService.uploadObject(objectKey, in, file.getSize(), contentType);
            LambdaUpdateWrapper<User> uw = new LambdaUpdateWrapper<>();
            uw.eq(User::getId, userId).set(User::getAvatarUrl, url);
            this.update(uw);
            return AvatarUrlVo.builder().avatarUrl(url).build();
        } catch (Exception e) {
            logger.error("【头像上传】失败 userId={}", userId, e);
            minioService.removeObjectQuietly(objectKey);
            throw new DihuanException(ResultCodeEnum.AVATAR_STORAGE_FAILED);
        }
    }

    @Override
    public void deleteAvatar() {
        StpUtil.checkLogin();
        Long userId = parseLoginId();
        User user = this.getById(userId);
        if (user == null) {
            return;
        }
        String url = user.getAvatarUrl();
        if (url == null || url.isBlank()) {
            return;
        }
        String key = minioService.objectKeyFromAvatarUrl(url);
        if (key != null) {
            try {
                minioService.removeObject(key);
            } catch (ErrorResponseException e) {
                if (!"NoSuchKey".equals(e.errorResponse().code())) {
                    logger.warn("【头像删除】MinIO 错误 userId={} key={}", userId, key, e);
                    throw new DihuanException(ResultCodeEnum.AVATAR_DELETE_FAILED);
                }
            } catch (Exception e) {
                logger.warn("【头像删除】失败 userId={} key={}", userId, key, e);
                throw new DihuanException(ResultCodeEnum.AVATAR_DELETE_FAILED);
            }
        }
        LambdaUpdateWrapper<User> uw = new LambdaUpdateWrapper<>();
        uw.eq(User::getId, userId).set(User::getAvatarUrl, null);
        this.update(uw);
    }

    private static Long parseLoginId() {
        Object loginIdObj = StpUtil.getLoginId();
        if (loginIdObj instanceof Long) {
            return (Long) loginIdObj;
        }
        return Long.parseLong(loginIdObj.toString());
    }

    private static String sanitizeAvatarFilename(String original) {
        String name = original != null ? original : "avatar.jpg";
        name = name.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.replaceAll("[^a-zA-Z0-9._\\u4e00-\\u9fa5-]", "_");
        if (name.isBlank()) {
            name = "avatar.jpg";
        }
        if (name.length() > 120) {
            int dot = name.lastIndexOf('.');
            String ext = dot > 0 ? name.substring(dot) : "";
            int baseLen = dot > 0 ? dot : Math.min(80, name.length());
            name = name.substring(0, Math.min(80, baseLen)) + ext;
        }
        return name;
    }

    /**
     * 登录参数校验
     */
    User validateUserLoginDtoAndGetUser(LoginUserDto loginUserDto){
        if (loginUserDto.getUsername() == null || loginUserDto.getUsername().isBlank()) {
            throw new DihuanException(ResultCodeEnum.USERNAME_EMPTY);
        }
        if (loginUserDto.getPassword() == null || loginUserDto.getPassword().isBlank()) {
            throw new DihuanException(ResultCodeEnum.PASSWORD_EMPTY);
        }

        // 查询用户
        User user = this.getOne(new QueryWrapper<User>().eq("username", loginUserDto.getUsername()));
        if (user == null) {
            throw new DihuanException(ResultCodeEnum.USERNAME_OR_PASSWORD_ERROR);
        }

        // 校验密码（与注册时相同的 AES 加密后比对）
        String encryptedPassword = EncryptionUtil.encrypt(loginUserDto.getPassword());
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new DihuanException(ResultCodeEnum.USERNAME_OR_PASSWORD_ERROR);
        }

        // 检查账号状态
        if (UserAccountStatusEnum.BANNED.equals(user.getStatus())) {
            throw new DihuanException(ResultCodeEnum.ACCOUNT_BANNED);
        }
        if (UserAccountStatusEnum.FROZEN.equals(user.getStatus())) {
            throw new DihuanException(ResultCodeEnum.ACCOUNT_FROZEN);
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
            throw new DihuanException(ResultCodeEnum.USERNAME_EMPTY);
        }
        if(registerUserDto.getPassword() == null){
            throw new DihuanException(ResultCodeEnum.PASSWORD_EMPTY);
        }
        if(registerUserDto.getEmail() == null){
            throw new DihuanException(ResultCodeEnum.EMAIL_EMPTY);
        }

        // 非重复判断 逐一判断
        // 判断用户名是否重复
        QueryWrapper<User> sameUsernameQueryWrapper = new QueryWrapper<User>().eq("username", registerUserDto.getUsername());
        boolean existSameUsernameUser = this.getOne(sameUsernameQueryWrapper)!=null;
        if(existSameUsernameUser){
            throw new DihuanException(ResultCodeEnum.USERNAME_ALREADY_EXISTS);
        }

        // 判断邮箱是否重复
        if(registerUserDto.getEmail() != null){
            QueryWrapper<User> sameEmailQueryWrapper = new QueryWrapper<User>().eq("email", registerUserDto.getEmail());
            boolean existSameEmailUser = this.getOne(sameEmailQueryWrapper)!=null;
            if(existSameEmailUser){
                throw new DihuanException(ResultCodeEnum.EMAIL_ALREADY_EXISTS);
            }
        }

        // 判断用户名是否符合规则 (长度为6-20位，只能包含字母、数字和下划线)
        if(!registerUserDto.getUsername().matches("^[a-zA-Z0-9_]{6,20}$")){
            throw new DihuanException(ResultCodeEnum.USERNAME_FORMAT_INVALID);
        }

        // 密码 6-20位，只能包含字母、数字和特殊字符
        if(!registerUserDto.getPassword().matches("^[a-zA-Z0-9_]{6,20}$")){
            throw new DihuanException(ResultCodeEnum.PASSWORD_FORMAT_INVALID);
        }

        // 邮箱 符合规则 (标准邮箱格式：包含@符号和域名)
        if(StrUtil.isNotBlank(registerUserDto.getEmail()) && !registerUserDto.getEmail().matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")){
            throw new DihuanException(ResultCodeEnum.EMAIL_FORMAT_INVALID);
        }

        // 校验邮件验证码（Redis key: email:verify:register:{email}，Hash: uuid, code）
        EmailVerificationUtils.verify(
                EmailConstantEnum.REGISTER_ACCOUNT,
                registerUserDto.getEmail(),
                registerUserDto.getCaptchaKey(),
                registerUserDto.getCaptchaCode(),
                stringRedisTemplate);
    }

    /**
     * 通过邮箱验证码修改密码：校验验证码 → 按邮箱查用户 → 更新密码 → 删除 Redis 验证码
     */
    @Override
    public void resetPassword(ResetPasswordDto dto) {
        if (StrUtil.isBlank(dto.getEmail())) {
            throw new DihuanException(ResultCodeEnum.EMAIL_EMPTY);
        }
        if (StrUtil.isBlank(dto.getCaptchaKey()) || StrUtil.isBlank(dto.getCaptchaCode())) {
            throw new DihuanException(ResultCodeEnum.EMAIL_VERIFICATION_CODE_ERROR);
        }
        if (StrUtil.isBlank(dto.getNewPassword())) {
            throw new DihuanException(ResultCodeEnum.PASSWORD_EMPTY);
        }
        if (StrUtil.isBlank(dto.getConfirmNewPassword())) {
            throw new DihuanException(ResultCodeEnum.PASSWORD_EMPTY);
        }
        if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
            throw new DihuanException(ResultCodeEnum.PASSWORD_CONFIRM_MISMATCH);
        }
        if (!dto.getEmail().matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            throw new DihuanException(ResultCodeEnum.EMAIL_FORMAT_INVALID);
        }
        if (!dto.getNewPassword().matches("^[a-zA-Z0-9_]{6,20}$")) {
            throw new DihuanException(ResultCodeEnum.PASSWORD_FORMAT_INVALID);
        }

        EmailVerificationUtils.verify(
                EmailConstantEnum.RESET_PASSWORD,
                dto.getEmail(),
                dto.getCaptchaKey(),
                dto.getCaptchaCode(),
                stringRedisTemplate);

        User user = this.getOne(new QueryWrapper<User>().eq("email", dto.getEmail()));
        if (user == null) {
            throw new DihuanException(ResultCodeEnum.EMAIL_NOT_REGISTERED);
        }

        String encryptedPassword = EncryptionUtil.encrypt(dto.getNewPassword());
        this.update(new LambdaUpdateWrapper<User>()
                .eq(User::getId, user.getId())
                .set(User::getPassword, encryptedPassword));

        String verifyKey = EmailConstantEnum.RESET_PASSWORD.verifyKey(dto.getEmail());
        stringRedisTemplate.delete(verifyKey);
        logger.info("【修改密码】邮箱 {} 密码已重置", dto.getEmail());
    }

    /**
     * 注销账号：校验当前用户邮箱验证码 → 逻辑删除用户 → 清除验证码 → 登出
     */
    @Override
    public void deleteAccount(DeleteAccountDto dto) {
        StpUtil.checkLogin();
        Long userId = parseLoginId();
        User user = this.getById(userId);
        if (user == null) {
            throw new DihuanException(ResultCodeEnum.NOT_LOGIN);
        }
        if (StrUtil.isBlank(user.getEmail())) {
            throw new DihuanException(ResultCodeEnum.EMAIL_NOT_BOUND_FOR_DELETE);
        }
        if (StrUtil.isBlank(dto.getCaptchaKey()) || StrUtil.isBlank(dto.getCaptchaCode())) {
            throw new DihuanException(ResultCodeEnum.EMAIL_VERIFICATION_CODE_ERROR);
        }
        EmailVerificationUtils.verify(
                EmailConstantEnum.DELETE_ACCOUNT,
                user.getEmail(),
                dto.getCaptchaKey(),
                dto.getCaptchaCode(),
                stringRedisTemplate);

        this.update(new UpdateWrapper<User>().eq("id", userId).set("is_delete", 1));
        String verifyKey = EmailConstantEnum.DELETE_ACCOUNT.verifyKey(user.getEmail());
        stringRedisTemplate.delete(verifyKey);
        StpUtil.logout();
        logger.info("【注销账号】userId={} 已注销", userId);
    }
}




