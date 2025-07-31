package com.skydss.debugdemo.component.mqtt;

import com.skydss.debugdemo.component.mqtt.common.ChannelName;
import com.skydss.debugdemo.component.mqtt.common.CloudApiTopicEnum;
import com.skydss.debugdemo.component.mqtt.common.SpringBeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.annotation.Router;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.integration.router.AbstractMessageRouter;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;

/**
 *
 * @author sean.zhou
 * @date 2021/11/10
 * @version 0.1
 */
@Component
public class InboundMessageRouter extends AbstractMessageRouter {

    private static final Logger log = LoggerFactory.getLogger(InboundMessageRouter.class);

    /**
     * All mqtt broker messages will arrive here before distributing them to different channels.
     * @param message message from mqtt broker
     * @return channel
     */
    /**
     * 根据消息确定目标通道
     * 该方法覆盖自父类，用于根据接收到的消息确定下一步的消息发送通道
     * 它首先解析消息的头部以获取主题，然后根据主题查找对应的通道名称，
     * 最后通过Spring的依赖注入获取对应的MessageChannel实例
     *
     * @param message 接收到的消息，包含头部信息和负载
     * @return 包含一个MessageChannel的集合，表示消息下一步发送到的通道
     */
    @Override
    @Router(inputChannel = ChannelName.INBOUND)
    protected Collection<MessageChannel> determineTargetChannels(Message<?> message) {
        // 获取消息的头部信息
        MessageHeaders headers = message.getHeaders();
        // 从头部信息中获取接收到的主题
        String topic = headers.get(MqttHeaders.RECEIVED_TOPIC).toString();
        // 获取消息的负载，并将其转换为字节数组
        byte[] payload = (byte[])message.getPayload();

        // 记录调试信息，包括主题和负载内容
        log.debug("received topic: {} \t payload =>{}", topic, new String(payload));

        // 根据主题查找对应的CloudApiTopic枚举
        CloudApiTopicEnum topicEnum = CloudApiTopicEnum.find(topic);
        // 通过Spring的依赖注入获取与枚举关联的MessageChannel实例
        MessageChannel bean = (MessageChannel) SpringBeanUtils.getBean(topicEnum.getBeanName());

        // 返回包含一个MessageChannel的集合
        return Collections.singleton(bean);
    }
}
