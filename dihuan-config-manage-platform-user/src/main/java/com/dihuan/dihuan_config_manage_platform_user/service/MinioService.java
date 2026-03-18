package com.dihuan.dihuan_config_manage_platform_user.service;

import com.dihuan.dihuan_config_manage_platform_user.config.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.ListObjectsArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.Result;
import io.minio.messages.Item;
import io.minio.SetBucketPolicyArgs;
import io.minio.errors.ErrorResponseException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * MinIO：头像上传、按对象键删除；根据 avatar_url 解析对象键（路径含 DihuanConfigManagePlatform/avatar/）
 */
@Service
@RequiredArgsConstructor
public class MinioService {

    private static final Logger log = LoggerFactory.getLogger(MinioService.class);

    public static final String AVATAR_OBJECT_PREFIX = "DihuanConfigManagePlatform/User/Avatar/";

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    /** 本进程内仅成功应用一次公开读策略，避免每次上传都 setBucketPolicy */
    private final AtomicBoolean publicReadPolicyApplied = new AtomicBoolean(false);

    @PostConstruct
    public void initBucketPublicRead() {
        if (!minioProperties.isPublicReadBucket()) {
            return;
        }
        try {
            ensureBucketExists();
            applyPublicReadPolicyOnce();
        } catch (Exception e) {
            log.warn("MinIO 启动时初始化桶/公开读策略失败，将在首次上传时重试: {}", e.getMessage());
        }
    }

    /**
     * 若桶不存在则创建（上传前调用；并发下重复创建会容错）；按需应用桶公开读策略
     */
    public void ensureBucketExists() throws Exception {
        String bucket = minioProperties.getBucket();
        if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            try {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("MinIO 桶已自动创建: {}", bucket);
            } catch (ErrorResponseException e) {
                if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                    throw e;
                }
            }
        }
        if (minioProperties.isPublicReadBucket()) {
            applyPublicReadPolicyOnce();
        }
    }

    /**
     * 桶策略：允许匿名 s3:GetObject，对象 URL 可在浏览器直接打开
     */
    private void applyPublicReadPolicyOnce() throws Exception {
        if (!publicReadPolicyApplied.compareAndSet(false, true)) {
            return;
        }
        try {
            String bucket = minioProperties.getBucket();
            String policy = publicReadPolicyJson(bucket);
            minioClient.setBucketPolicy(
                    SetBucketPolicyArgs.builder().bucket(bucket).config(policy).build());
            log.info("MinIO 桶已配置公开读: {}", bucket);
        } catch (Exception e) {
            publicReadPolicyApplied.set(false);
            throw e;
        }
    }

    private static String publicReadPolicyJson(String bucket) {
        return """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": {"AWS": ["*"]},
                      "Action": ["s3:GetObject"],
                      "Resource": ["arn:aws:s3:::%s/*"]
                    }
                  ]
                }
                """.formatted(bucket);
    }

    /**
     * 上传对象，返回写入 user.avatar_url 的完整 URL
     */
    public String uploadObject(String objectKey, InputStream stream, long size, String contentType) throws Exception {
        ensureBucketExists();
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(minioProperties.getBucket())
                        .object(objectKey)
                        .stream(stream, size, -1)
                        .contentType(contentType != null ? contentType : "application/octet-stream")
                        .build());
        return buildPublicUrl(objectKey);
    }

    public void removeObject(String objectKey) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(minioProperties.getBucket())
                        .object(objectKey)
                        .build());
    }

    /**
     * 上传新头像前：删除该用户在 MinIO 下已存在的全部头像对象（键前缀 {AVATAR_OBJECT_PREFIX}{userId}_）。
     * 不依赖库里 avatar_url 是否为外链默认图，避免遗留孤儿文件。
     */
    public void removeAllUserAvatarObjectsBeforeUpload(long userId) {
        String prefix = AVATAR_OBJECT_PREFIX + userId + "_";
        try {
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(minioProperties.getBucket()).build())) {
                return;
            }
        } catch (Exception e) {
            log.debug("removeAllUserAvatarObjectsBeforeUpload bucket check: {}", e.getMessage());
            return;
        }
        try {
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(minioProperties.getBucket())
                            .prefix(prefix)
                            .recursive(true)
                            .build());
            for (Result<Item> r : results) {
                Item item;
                try {
                    item = r.get();
                } catch (Exception e) {
                    continue;
                }
                if (item.isDir()) {
                    continue;
                }
                removeObjectQuietly(item.objectName());
            }
        } catch (Exception e) {
            log.warn("列举/删除用户历史头像失败 userId={}: {}", userId, e.getMessage());
        }
    }

    /**
     * 从用户表中的头像 URL 解析 MinIO 对象键；非本业务路径（如默认外链头像）返回 null，调用方仅清库不删桶内对象。
     */
    public String objectKeyFromAvatarUrl(String avatarUrl) {
        if (avatarUrl == null || avatarUrl.isBlank()) {
            return null;
        }
        int idx = avatarUrl.indexOf(AVATAR_OBJECT_PREFIX);
        if (idx < 0) {
            return null;
        }
        String key = avatarUrl.substring(idx);
        int q = key.indexOf('?');
        if (q >= 0) {
            key = key.substring(0, q);
        }
        key = key.split("#")[0].trim();
        if (!key.startsWith(AVATAR_OBJECT_PREFIX) || key.length() <= AVATAR_OBJECT_PREFIX.length()) {
            return null;
        }
        return key;
    }

    public String buildPublicUrl(String objectKey) {
        String base = minioProperties.getPublicUrlPrefix().replaceAll("/$", "");
        String key = objectKey.startsWith("/") ? objectKey.substring(1) : objectKey;
        return base + "/" + key;
    }

    /**
     * 删除失败时记录日志（如无权限、对象不存在等）
     */
    public void removeObjectQuietly(String objectKey) {
        try {
            removeObject(objectKey);
        } catch (ErrorResponseException e) {
            if (e.errorResponse().code().equals("NoSuchKey")) {
                log.debug("MinIO object already absent: {}", objectKey);
            } else {
                log.warn("MinIO remove failed: {} {}", objectKey, e.getMessage());
            }
        } catch (Exception e) {
            log.warn("MinIO remove failed: {} {}", objectKey, e.getMessage());
        }
    }
}
