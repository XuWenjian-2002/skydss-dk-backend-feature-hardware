package com.skydss.debugdemo.component.mqtt;

import com.fasterxml.jackson.core.type.TypeReference;
import com.skydss.debugdemo.component.mqtt.common.ChannelName;
import com.skydss.debugdemo.component.mqtt.common.Common;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsResponse;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Objects;

/**
 * @version 1.2
 */
@Component
public class ReplyHandler {

    /**
     * 处理来自主题“/requests_reply”的回复消息。
     * 该方法负责解析消息内容，根据消息类型进行相应的处理，并将处理结果存入对应的通道中。
     *
     * @param message   reply message
     * @throws IOException
     */
    @ServiceActivator(inputChannel = ChannelName.INBOUND_REQUESTS_REPLY)
    public void requestsReply(Message<?> message) throws IOException {
        // 获取消息的有效载荷，并将其转换为 byte[] 类型
        byte[] payload = (byte[])message.getPayload();

        // 使用 ObjectMapper 将载荷解析为 TopicServicesResponse 对象
        TopicRequestsResponse receiver = Common.getObjectMapper()
                .readValue(payload, new TypeReference<>() {});

        // 根据接收到的 tid 获取 Chan 实例
        Chan chan = Chan.getInstance(receiver.getTid(), false);

        // 如果 Chan 实例为空，则直接返回，不进行后续处理
        if (Objects.isNull(chan)) {
            return;
        }

        // 将处理后的接收器放入通道中
        chan.put(receiver);
    }

    /**
     * 处理来自主题“/status_reply”的回复消息。
     * 该方法负责解析消息内容，根据消息类型进行相应的处理，并将处理结果存入对应的通道中。
     *
     * @param message   reply message
     * @throws IOException
     */
    @ServiceActivator(inputChannel = ChannelName.INBOUND_STATUS_REPLY)
    public void statusReply(Message<?> message) throws IOException {
        // 获取消息的有效载荷，并将其转换为 byte[] 类型
        byte[] payload = (byte[])message.getPayload();

        // 使用 ObjectMapper 将载荷解析为 TopicServicesResponse 对象
        TopicRequestsResponse receiver = Common.getObjectMapper()
                .readValue(payload, new TypeReference<>() {});

        // 根据接收到的 tid 获取 Chan 实例
        Chan chan = Chan.getInstance(receiver.getTid(), false);

        // 如果 Chan 实例为空，则直接返回，不进行后续处理
        if (Objects.isNull(chan)) {
            return;
        }

        // 将处理后的接收器放入通道中
        chan.put(receiver);
    }
}
