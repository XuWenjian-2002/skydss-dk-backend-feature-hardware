package com.skydss.dataaccess.component.oss.model;

import com.dji.sdk.cloudapi.storage.OssTypeEnum;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @version 0.2
 * OssConfiguration 类用于配置对象存储服务（OSS）的相关参数。
 * 通过该类，可以集中管理 OSS 的配置信息，如提供商、认证信息、存储桶名称等。
 */
@ConfigurationProperties(prefix = "oss")
@Component
public class OssConfiguration {

    /**
     * 对象存储服务的提供商类型。
     * @see OssTypeEnum
     */
    public static OssTypeEnum provider;

    /**
     * 指示是否启用对象存储服务。
     */
    public static boolean enable;

    /**
     * 对象存储服务的终点地址（Endpoint）。
     * 协议需要包含在地址的开头。
     */
    public static String endpoint;

    /**
     * 访问对象存储服务的访问密钥。
     */
    public static String accessKey;

    /**
     * 访问对象存储服务的秘密密钥。
     */
    public static String secretKey;

    /**
     * 对象存储服务所在区域。
     */
    public static String region;

    /**
     * 过期时间设置，通常用于签名或临时凭证的有效期。
     */
    public static Long expire;

    /**
     * 角色会话名称，用于身份临时凭证的获取。
     */
    public static String roleSessionName;

    /**
     * 角色的 ARN（Amazon Resource Name），用于跨账户访问资源。
     */
    public static String roleArn;

    /**
     * 对象存储服务中的存储桶名称。
     */
    public static String bucket;

    /**
     * 存储桶中的对象目录前缀。
     * 用于对存储在存储桶中的对象进行分类或组织。
     */
    public static String objectDirPrefix;

    /**
     * 设置对象存储服务的提供商类型。
     * @param provider 对象存储服务的提供商类型。
     * @see OssTypeEnum
     */
    public void setProvider(OssTypeEnum provider) {
        OssConfiguration.provider = provider;
    }

    /**
     * 设置是否启用对象存储服务。
     * @param enable 指示是否启用对象存储服务。
     */
    public void setEnable(boolean enable) {
        OssConfiguration.enable = enable;
    }

    /**
     * 设置对象存储服务的终点地址（Endpoint）。
     * @param endpoint 对象存储服务的终点地址。
     */
    public void setEndpoint(String endpoint) {
        OssConfiguration.endpoint = endpoint;
    }

    /**
     * 设置访问对象存储服务的访问密钥。
     * @param accessKey 访问对象存储服务的访问密钥。
     */
    public void setAccessKey(String accessKey) {
        OssConfiguration.accessKey = accessKey;
    }

    /**
     * 设置访问对象存储服务的秘密密钥。
     * @param secretKey 访问对象存储服务的秘密密钥。
     */
    public void setSecretKey(String secretKey) {
        OssConfiguration.secretKey = secretKey;
    }

    /**
     * 设置对象存储服务所在区域。
     * @param region 对象存储服务所在区域。
     */
    public void setRegion(String region) {
        OssConfiguration.region = region;
    }

    /**
     * 设置过期时间。
     * @param expire 过期时间设置。
     */
    public void setExpire(Long expire) {
        OssConfiguration.expire = expire;
    }

    /**
     * 设置角色会话名称。
     * @param roleSessionName 角色会话名称。
     */
    public void setRoleSessionName(String roleSessionName) {
        OssConfiguration.roleSessionName = roleSessionName;
    }

    /**
     * 设置角色的 ARN（Amazon Resource Name）。
     * @param roleArn 角色的 ARN。
     */
    public void setRoleArn(String roleArn) {
        OssConfiguration.roleArn = roleArn;
    }

    /**
     * 设置对象存储服务中的存储桶名称。
     * @param bucket 存储桶名称。
     */
    public void setBucket(String bucket) {
        OssConfiguration.bucket = bucket;
    }

    /**
     * 设置存储桶中的对象目录前缀。
     * @param objectDirPrefix 对象目录前缀。
     */
    public void setObjectDirPrefix(String objectDirPrefix) {
        OssConfiguration.objectDirPrefix = objectDirPrefix;
    }
}



