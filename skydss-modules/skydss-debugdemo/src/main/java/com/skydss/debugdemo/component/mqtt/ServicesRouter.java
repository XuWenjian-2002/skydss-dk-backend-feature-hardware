package com.skydss.debugdemo.component.mqtt;

import com.skydss.debugdemo.component.mqtt.common.ChannelName;
import com.skydss.debugdemo.component.mqtt.common.Common;
import com.skydss.debugdemo.component.mqtt.exception.CloudSDKException;
import com.skydss.debugdemo.component.mqtt.model.TopicServicesRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.IntegrationFlows;

import java.io.IOException;
import java.util.Arrays;

/**
 * @author sean
 * @version 1.0
 * @date 2022/5/25
 */
@Configuration
public class ServicesRouter {

/*
    @Resource
    private MqttGatewayPublish gatewayPublish;
*/

    @Bean
    public IntegrationFlow requestsMethodRouterFlow() {
        return IntegrationFlows
                .from(ChannelName.INBOUND_SERVICES)
                .<byte[], TopicServicesRequest>transform(payload -> {
                    try {
                        TopicServicesRequest response = Common.getObjectMapper().readValue(payload, TopicServicesRequest.class);
                        return response;
                    } catch (IOException e) {
                        throw new CloudSDKException(e);
                    }
                })
                .<TopicServicesRequest, ServicesMethodEnum>route(
                        receiver -> ServicesMethodEnum.find(receiver.getMethod()),
                                mapping -> Arrays.stream(ServicesMethodEnum.values()).forEach(
                                        methodEnum -> mapping.channelMapping(methodEnum, methodEnum.getChannelName())))
                .get();
    }

    /*@Bean
    public IntegrationFlow replyRequestsMethod() {
        return IntegrationFlows
                .from(ChannelName.OUTBOUND_SERVICES)
                .handle(this::publish)
                .nullChannel();
    }*/

    /*private TopicServicesResponse publish(TopicServicesResponse request, MessageHeaders headers) {
        if (Objects.isNull(request)) {
            throw new CloudSDKException(CloudSDKErrorEnum.INVALID_PARAMETER, "The return value cannot be null.");
        }
        gatewayPublish.publishReply(request, headers);
        return request;
    }*/
}
