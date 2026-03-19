package com.dihuan.dihuan_config_manage_platform_user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_common.utils.email.EmailConstantEnum;
import com.dihuan.dihuan_config_manage_platform_common.utils.email.EmailVerificationCodeVo;
import com.dihuan.dihuan_config_manage_platform_common.utils.email.EmailVerificationUtils;
import com.dihuan.dihuan_config_manage_platform_model.entity.user.User;
import com.dihuan.dihuan_config_manage_platform_user.service.UserEmailService;
import com.dihuan.dihuan_config_manage_platform_user.service.UserService;
import freemarker.template.Configuration;
import freemarker.template.Template;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户邮件验证码服务实现：生成验证码写 Redis，异步发送邮件。
 * 仅在配置了 spring.mail.host 时注册，未配置时应用可正常启动（邮件接口不可用）。
 *
 * @author 迪幻
 */
@Service
@ConditionalOnProperty(prefix = "spring.mail", name = "host")
public class UserEmailServiceImpl implements UserEmailService {

    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private Configuration configuration;
    @Autowired
    private org.springframework.data.redis.core.StringRedisTemplate stringRedisTemplate;
    @Autowired
    private UserService userService;
    @Autowired
    @Lazy
    private UserEmailService self;

    @Value("${spring.mail.username:}")
    private String fromAddress;
    @Value("${dihuan.email.subject.register:迪幻配置管理平台 - 注册验证码}")
    private String subjectRegister;
    @Value("${dihuan.email.subject.resetPassword:迪幻配置管理平台 - 密码重置验证码}")
    private String subjectResetPassword;
    @Value("${dihuan.email.subject.deleteAccount:迪幻配置管理平台 - 注销账号验证码}")
    private String subjectDeleteAccount;

    @Override
    public String sendRegisterCode(String email) {
        validateEmail(email);
        LambdaQueryWrapper<User> q = new LambdaQueryWrapper<>();
        q.eq(User::getEmail, email);
        if (userService.getOne(q) != null) {
            throw new DihuanException(ResultCodeEnum.EMAIL_ALREADY_REGISTERED);
        }
        EmailVerificationUtils.checkRateLimit(email, stringRedisTemplate);
        EmailVerificationCodeVo vo = EmailVerificationUtils.createAndStore(
                EmailConstantEnum.REGISTER_ACCOUNT, email, stringRedisTemplate);
        EmailVerificationUtils.setRateLimit(email, stringRedisTemplate);
        self.asyncSendRegisterEmail(email, vo);
        return vo.getUuid();
    }

    @Override
    public String sendResetPasswordCode(String email) {
        validateEmail(email);
        LambdaQueryWrapper<User> q = new LambdaQueryWrapper<>();
        q.eq(User::getEmail, email);
        User user = userService.getOne(q);
        if (user == null) {
            throw new DihuanException(ResultCodeEnum.EMAIL_NOT_REGISTERED);
        }
        String displayName = StrUtil.isNotBlank(user.getNickname()) ? user.getNickname() : "用户";
        EmailVerificationUtils.checkRateLimit(email, stringRedisTemplate);
        EmailVerificationCodeVo vo = EmailVerificationUtils.createAndStore(
                EmailConstantEnum.RESET_PASSWORD, email, stringRedisTemplate);
        EmailVerificationUtils.setRateLimit(email, stringRedisTemplate);
        self.asyncSendResetPasswordEmail(email, displayName, vo);
        return vo.getUuid();
    }

    @Override
    public String sendDeleteAccountCode() {
        StpUtil.checkLogin();
        Object loginIdObj = StpUtil.getLoginId();
        Long loginId = loginIdObj instanceof Long ? (Long) loginIdObj : Long.parseLong(loginIdObj.toString());
        com.dihuan.dihuan_config_manage_platform_model.entity.user.User user = userService.getById(loginId);
        if (user == null) {
            throw new DihuanException(ResultCodeEnum.NOT_LOGIN);
        }
        String email = user.getEmail();
        if (StrUtil.isBlank(email) || !email.matches(EMAIL_REGEX)) {
            throw new DihuanException(ResultCodeEnum.EMAIL_NOT_BOUND_FOR_DELETE);
        }
        EmailVerificationUtils.checkRateLimit(email, stringRedisTemplate);
        EmailVerificationCodeVo vo = EmailVerificationUtils.createAndStore(
                EmailConstantEnum.DELETE_ACCOUNT, email, stringRedisTemplate);
        EmailVerificationUtils.setRateLimit(email, stringRedisTemplate);
        String displayName = StrUtil.isNotBlank(user.getNickname()) ? user.getNickname() : "用户";
        self.asyncSendDeleteAccountEmail(email, displayName, vo);
        return vo.getUuid();
    }

    @Async("mailExecutor")
    public void asyncSendRegisterEmail(String email, EmailVerificationCodeVo vo) {
        try {
            Map<String, Object> model = new HashMap<>();
            model.put("verificationCode", vo.getCode());
            model.put("ttl", EmailConstantEnum.REGISTER_ACCOUNT.getTtl());
            Template template = configuration.getTemplate("email/registerAccount/register-account.ftl");
            String html = FreeMarkerTemplateUtils.processTemplateIntoString(template, model);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(StrUtil.isNotBlank(fromAddress) ? fromAddress : "noreply@dihuan.com");
            helper.setTo(email);
            helper.setSubject(subjectRegister);
            helper.setText(html, true);
            ClassPathResource imgResource = new ClassPathResource("templates/email/dihuanImage.png");
            helper.addInline("dihuanImage", new ByteArrayResource(imgResource.getContentAsByteArray()), "image/png");
            mailSender.send(message);
        } catch (Exception e) {
            throw new DihuanException(ResultCodeEnum.EMAIL_SEND_REGISTER_CODE_FAILED);
        }
    }

    @Async("mailExecutor")
    public void asyncSendResetPasswordEmail(String email, String name, EmailVerificationCodeVo vo) {
        try {
            Map<String, Object> model = new HashMap<>();
            model.put("name", name);
            model.put("verificationCode", vo.getCode());
            model.put("ttl", EmailConstantEnum.RESET_PASSWORD.getTtl());
            Template template = configuration.getTemplate("email/resetPassword/password-reset.ftl");
            String html = FreeMarkerTemplateUtils.processTemplateIntoString(template, model);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(StrUtil.isNotBlank(fromAddress) ? fromAddress : "noreply@dihuan.com");
            helper.setTo(email);
            helper.setSubject(subjectResetPassword);
            helper.setText(html, true);
            ClassPathResource imgResource = new ClassPathResource("templates/email/dihuanImage.png");
            helper.addInline("dihuanImage", new ByteArrayResource(imgResource.getContentAsByteArray()), "image/png");
            mailSender.send(message);
        } catch (Exception e) {
            throw new DihuanException(ResultCodeEnum.EMAIL_SEND_RESET_PASSWORD_CODE_FAILED);
        }
    }

    @Async("mailExecutor")
    public void asyncSendDeleteAccountEmail(String email, String name, EmailVerificationCodeVo vo) {
        try {
            Map<String, Object> model = new HashMap<>();
            model.put("name", name);
            model.put("verificationCode", vo.getCode());
            model.put("ttl", EmailConstantEnum.DELETE_ACCOUNT.getTtl());
            Template template = configuration.getTemplate("email/deleteAccount/delete-account.ftl");
            String html = FreeMarkerTemplateUtils.processTemplateIntoString(template, model);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(StrUtil.isNotBlank(fromAddress) ? fromAddress : "noreply@dihuan.com");
            helper.setTo(email);
            helper.setSubject(subjectDeleteAccount);
            helper.setText(html, true);
            ClassPathResource imgResource = new ClassPathResource("templates/email/dihuanImage.png");
            helper.addInline("dihuanImage", new ByteArrayResource(imgResource.getContentAsByteArray()), "image/png");
            mailSender.send(message);
        } catch (Exception e) {
            throw new DihuanException(ResultCodeEnum.EMAIL_SEND_DELETE_ACCOUNT_CODE_FAILED);
        }
    }

    private void validateEmail(String email) {
        if (StrUtil.isBlank(email) || !email.matches(EMAIL_REGEX)) {
            throw new DihuanException(ResultCodeEnum.EMAIL_FORMAT_INVALID);
        }
    }
}
