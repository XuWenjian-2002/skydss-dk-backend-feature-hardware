package com.skydss.dataaccess.dji.manage.service.impl;

import com.dji.sdk.cloudapi.config.ProductConfigResponse;
import com.dji.sdk.cloudapi.config.RequestsConfigRequest;
import com.dji.sdk.cloudapi.config.api.AbstractConfigService;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.requests.TopicRequestsRequest;
import com.dji.sdk.mqtt.requests.TopicRequestsResponse;
import com.skydss.dataaccess.common.error.CommonErrorEnum;
import com.skydss.dataaccess.common.util.SpringBeanUtilsTest;
import com.skydss.dataaccess.dji.manage.model.dto.ProductConfigDTO;
import com.skydss.dataaccess.dji.manage.model.enums.CustomizeConfigScopeEnum;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 配置更新功能
 * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
 *
 * @version 1.3
 */
@Service
public class RequestConfigContext extends AbstractConfigService {

    /**
     * 接收机场获取配置消息并处理
     *
     * @param request 配置请求数据，包含配置范围等信息
     * @param headers 消息头，用于传递与消息相关的信息
     * @return 返回包含产品配置响应的TopicRequestsResponse对象
     */
    @Override
    public TopicRequestsResponse<ProductConfigResponse> requestsConfig(TopicRequestsRequest<RequestsConfigRequest> request, MessageHeaders headers) {
        // 从请求中提取配置接收器数据
        RequestsConfigRequest configReceiver = request.getData();

        // 根据配置范围查找对应的自定义配置范围枚举 product
        Optional<CustomizeConfigScopeEnum> scopeEnumOpt = CustomizeConfigScopeEnum.find(configReceiver.getConfigScope().getScope());

        // 如果未找到匹配的枚举，则返回非法参数错误响应
        if (scopeEnumOpt.isEmpty()) {
            return new TopicRequestsResponse().setData(MqttReply.error(CommonErrorEnum.ILLEGAL_ARGUMENT));
        }

        // 根据匹配到的枚举类型获取对应的Spring Bean，并从中获取配置信息
        ProductConfigDTO config = (ProductConfigDTO) SpringBeanUtilsTest.getBean(scopeEnumOpt.get().getClazz()).getConfig();

        // 构建并返回包含产品配置信息的响应对象
        return new TopicRequestsResponse<ProductConfigResponse>().setData(
                new ProductConfigResponse()
                        .setNtpServerHost(config.getNtpServerHost()) // 设置NTP服务器主机
                        .setAppId(config.getAppId())               // 设置应用ID
                        .setAppKey(config.getAppKey())             // 设置应用密钥
                        .setAppLicense(config.getAppLicense())     // 设置应用许可
        );
    }

}
