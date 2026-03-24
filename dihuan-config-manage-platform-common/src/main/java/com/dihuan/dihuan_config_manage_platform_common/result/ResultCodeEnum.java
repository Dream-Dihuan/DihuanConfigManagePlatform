package com.dihuan.dihuan_config_manage_platform_common.result;

import lombok.Getter;

/**
 *  统一返回结果状态信息类
 */
@Getter
public enum ResultCodeEnum {

    SUCCESS(200,"成功"),
    FAIL(201,"失败"),

    // ========== 邮件验证码相关 (202-220) ==========
    EMAIL_FORMAT_INVALID(202, "邮箱格式不正确"),
    EMAIL_ALREADY_REGISTERED(203, "该邮箱已注册"),
    EMAIL_NOT_REGISTERED(204, "该邮箱未注册，无法重置密码"),
    EMAIL_VERIFICATION_CODE_EXPIRED(205, "验证码已过期"),
    EMAIL_VERIFICATION_CODE_ERROR(206, "验证码错误"),
    EMAIL_VERIFICATION_CODE_EMAIL_MISMATCH(207, "验证码与邮箱不匹配"),
    EMAIL_SEND_TOO_FREQUENTLY(208, "发送过于频繁，请1分钟后再试"),
    EMAIL_SEND_REGISTER_CODE_FAILED(209, "发送注册验证码邮件失败"),
    EMAIL_SEND_RESET_PASSWORD_CODE_FAILED(210, "发送重置密码验证码邮件失败"),
    EMAIL_SEND_DELETE_ACCOUNT_CODE_FAILED(211, "发送注销账号验证码邮件失败"),
    EMAIL_NOT_BOUND_FOR_DELETE(212, "账号未绑定邮箱，无法发送注销验证码"),

    // ========== 用户相关 (221-250) ==========
    USERNAME_EMPTY(221, "用户名不能为空"),
    PASSWORD_EMPTY(222, "密码不能为空"),
    EMAIL_EMPTY(223, "邮箱不能为空"),
    USERNAME_OR_PASSWORD_ERROR(224, "用户名或密码错误"),
    USERNAME_ALREADY_EXISTS(225, "用户名已存在"),
    EMAIL_ALREADY_EXISTS(226, "邮箱已存在"),
    USERNAME_FORMAT_INVALID(227, "用户名不符合规则，长度为6-20位，只能包含字母、数字和下划线"),
    PASSWORD_FORMAT_INVALID(228, "密码不符合规则，6-20位，只能包含字母、数字和特殊字符"),
    ACCOUNT_BANNED(229, "账号已被封禁，请联系管理员"),
    ACCOUNT_FROZEN(230, "账号已被冻结，请联系管理员"),
    PASSWORD_CONFIRM_MISMATCH(231, "两次输入的密码不一致"),

    // ========== 参数校验相关 (251-300) ==========
    DATA_EMPTY(251, "数据不能为空"),
    ENCODED_DATA_EMPTY(252, "编码数据不能为空"),
    DATA_OR_KEY_EMPTY(253, "数据和密钥不能为空"),
    ENCRYPTED_DATA_OR_KEY_EMPTY(254, "加密数据和密钥不能为空"),
    DATA_OR_PUBLIC_KEY_EMPTY(255, "数据和公钥不能为空"),
    ENCRYPTED_DATA_OR_PUBLIC_KEY_EMPTY(256, "加密数据和公钥不能为空"),
    DATA_OR_PRIVATE_KEY_EMPTY(257, "数据和私钥不能为空"),
    ENCRYPTED_DATA_OR_PRIVATE_KEY_EMPTY(258, "加密数据和私钥不能为空"),
    ILLEGAL_ENUM_VALUE(259, "非法的枚举值"),

    // ========== 加密相关 (301-330) ==========
    ENCRYPT_KEY_NOT_CONFIGURED(301, "配置项 dihuan.encryptKey 不能为空，请在 application.yml 中配置"),
    ENCRYPT_KEY_NOT_INITIALIZED(302, "加密密钥未初始化，请确保已配置 dihuan.encryptKey"),
    ENCRYPT_FAILED(303, "加密失败"),
    DECRYPT_FAILED(304, "解密失败"),
    MD5_DIGEST_FAILED(305, "MD5摘要失败"),
    SHA256_DIGEST_FAILED(306, "SHA-256摘要失败"),

    // ========== 认证授权相关 (401-420) ==========
    NOT_LOGIN(401, "未登录，请先登录"),

    // ========== 头像 / 文件 (421-430) ==========
    AVATAR_FILE_EMPTY(421, "请选择要上传的头像文件"),
    AVATAR_FILE_TYPE_NOT_SUPPORTED(422, "仅支持 JPG、PNG、GIF、WebP 图片"),
    AVATAR_FILE_TOO_LARGE(423, "头像文件大小不能超过 2MB"),
    AVATAR_STORAGE_FAILED(424, "头像存储失败，请稍后重试"),
    AVATAR_DELETE_FAILED(425, "头像文件删除失败，请稍后重试"),

    // ========== 工作域 (431-440) ==========
    WORKSPACE_NOT_FOUND(431, "工作域不存在"),
    WORKSPACE_NO_PERMISSION(432, "只有创建者可以操作该工作域"),
    NOT_WORKSPACE_MEMBER(433, "您不是该工作域的成员"),
    CANNOT_KICK_WORKSPACE_OWNER(434, "不能将工作域创建者移出工作域"),
    WORKSPACE_FEATURE_NO_PERMISSION(435, "您没有该工作域下的相应权限"),

    // ========== 项目 (441-450) ==========
    PROJECT_NOT_FOUND(441, "项目不存在"),
    PROJECT_NO_PERMISSION(442, "只有项目创建者可以执行该操作"),
    NOT_PROJECT_MEMBER(443, "您不是该项目的成员"),
    CANNOT_KICK_PROJECT_OWNER(444, "不能将项目创建者移出项目"),
    PROJECT_FEATURE_NO_PERMISSION(445, "您没有该项目下的相应权限"),

    // ========== 应用 (446-455) ==========
    APPLICATION_NOT_FOUND(446, "应用不存在"),
    APPLICATION_NO_PERMISSION(447, "只有应用创建者可以执行该操作"),
    NOT_APPLICATION_MEMBER(448, "您不是该应用的成员"),
    CANNOT_KICK_APPLICATION_OWNER(449, "不能将应用创建者移出应用"),

    // ========== 资源树 / ResourceKind (456-465) ==========
    /** 种类编码无效：详情 resourceType；子项 parentType（须为 ScopeTypeEnum 1-4）或 childType（ResourceKindEnum） */
    RESOURCE_KIND_CODE_INVALID(456, "资源种类编码无效：parentType 不得为 0；须为父容器类型 1-工作域/2-项目/3-应用/4-文件夹。子项查询中 childType 可为 0 或省略表示不限定"),
    /** parentId 非虚拟根且在库中找不到对应工作域/项目/应用 */
    RESOURCE_PARENT_ENTITY_NOT_FOUND(457, "parentId 对应资源不存在，无法列出子项"),
    /** 项目只能从属于工作域、应用只能从属于项目等 */
    RESOURCE_RELATION_PARENT_CHILD_MISMATCH(458, "资源父子关系不合法"),
    FOLDER_NOT_FOUND(459, "文件夹不存在"),
    FOLDER_NO_PERMISSION(460, "无权操作该文件夹（仅创建者可更新/删除；在文件夹下新建子项须为文件夹创建者）"),

    // ========== 配置管理 (461-465) ==========
    CONFIGURATION_NOT_FOUND(461, "配置不存在"),
    CONFIGURATION_NO_PERMISSION(462, "您没有该配置的相应权限");


    // 状态码
    private final Integer code;

    // 返回消息
    private final String message;

    ResultCodeEnum(Integer code,String message){
        this.code=code;
        this.message = message;
    }
}
