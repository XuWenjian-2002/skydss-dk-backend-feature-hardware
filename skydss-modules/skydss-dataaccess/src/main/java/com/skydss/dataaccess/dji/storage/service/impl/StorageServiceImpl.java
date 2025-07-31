package com.skydss.dataaccess.dji.storage.service.impl;

import com.dji.sdk.cloudapi.media.StorageConfigGet;
import com.dji.sdk.cloudapi.media.api.AbstractMediaService;
import com.dji.sdk.cloudapi.storage.StsCredentialsResponse;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.requests.TopicRequestsRequest;
import com.dji.sdk.mqtt.requests.TopicRequestsResponse;
import com.skydss.dataaccess.component.oss.model.OssConfiguration;
import com.skydss.dataaccess.component.oss.service.impl.OssServiceContext;
import com.skydss.dataaccess.dji.storage.service.IStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

/**
 * 存储管理
 *
 * @version 0.3
 */
@Service
public class StorageServiceImpl extends AbstractMediaService implements IStorageService {

    @Autowired
    private OssServiceContext ossService;

    /**
     * 获取STS（Security Token Service）凭证响应对象
     * 该方法用于组装并返回一个包含STS凭证信息的响应对象，用于后续的OSS（Object Storage Service）操作
     *
     * @return StsCredentialsResponse 包含STS凭证信息的响应对象
     */
    @Override
    public StsCredentialsResponse getSTSCredentials() {
        // 创建并返回一个StsCredentialsResponse对象，设置其属性值
        return new StsCredentialsResponse()
                .setEndpoint(OssConfiguration.endpoint) // 设置OSS服务的访问地址
                .setBucket(OssConfiguration.bucket) // 设置OSS中的bucket名称
                .setCredentials(ossService.getCredentials()) // 设置STS凭证信息
                .setProvider(OssConfiguration.provider) // 设置凭证提供者信息
                .setObjectKeyPrefix(OssConfiguration.objectDirPrefix) // 设置对象键的前缀
                .setRegion(OssConfiguration.region); // 设置OSS服务所在的地域
    }

    @Override
    /**
     * 处理获取上传临时凭证请求
     *
     * @param response
     * @param headers
     * @return 包含成功回复数据的TopicRequestsResponse对象，回复数据中包含STS凭证信息
     */
    public TopicRequestsResponse<MqttReply<StsCredentialsResponse>> storageConfigGet(TopicRequestsRequest<StorageConfigGet> response, MessageHeaders headers) {
        // 创建并返回一个成功的回复对象，包含通过getSTSCredentials方法获取的STS凭证信息
        return new TopicRequestsResponse<MqttReply<StsCredentialsResponse>>().setData(MqttReply.success(getSTSCredentials()));
    }
}
