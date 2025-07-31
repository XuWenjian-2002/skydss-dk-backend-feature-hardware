package com.skydss.dataaccess.dji.manage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 产品配置数据传输对象
 * 用于封装产品相关的配置信息，便于在系统间传输和使用
 * @version 1.3
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductConfigDTO {

    /**
     * NTP服务器主机名
     * 用于时间同步，确保分布式系统中的时间一致性
     */
    private String ntpServerHost;

    /**
     * 应用程序ID
     * 唯一标识一个应用程序，用于在后端系统中进行应用级别的区分和管理
     */
    private String appId;

    /**
     * 应用程序密钥
     * 用于应用程序的身份验证和授权，确保应用与后端服务的安全交互
     */
    private String appKey;

    /**
     * 应用程序许可证
     * 证明应用程序的合法性和授权信息，确保应用的合法使用和访问权限
     */
    private String appLicense;
}
