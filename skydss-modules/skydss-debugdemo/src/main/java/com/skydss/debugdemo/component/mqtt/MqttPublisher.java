package com.skydss.debugdemo.component.mqtt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.skydss.debugdemo.component.mqtt.common.Common;
import com.skydss.debugdemo.component.mqtt.model.CommonTopicRequest;
import com.skydss.debugdemo.component.mqtt.model.CommonTopicResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MqttPublisher {

    private static final Logger log = LoggerFactory.getLogger(MqttPublisher.class);

    private static final int DEFAULT_QOS = 0;

    public static final int DEFAULT_RETRY_COUNT = 2;

    public static final int DEFAULT_RETRY_TIMEOUT = 3000;

    @Autowired
    private IMqttMessageGateway mqttMessageGateway;

    @Autowired
    private RequestsSubscribe requestsSubscribe;

    /**
     * 发布消息到指定主题
     *
     * @param topic 消息要发布的主题，主题是消息路由的标识
     * @param qos 消息的服务质量等级，决定了消息的发送机制和可靠性
     * @param request 包含要发送的消息的请求对象，提供了消息的具体内容
     */
    public void publish(String topic, int qos, CommonTopicRequest request) {
        try {
            // 记录发送主题和负载的日志，用于调试和排错
            log.debug("send topic: {}, payload: {}", topic, request.toString());

            // 将请求对象序列化为JSON格式的字节数组，以便传输
            byte[] payload = Common.getObjectMapper().writeValueAsBytes(request);

            // 使用提供的主题、序列化后的消息负载和QoS等级发布消息
            mqttMessageGateway.publish(topic, payload, qos);
        } catch (JsonProcessingException e) {
            // 记录消息发布失败的错误日志，包括请求对象的信息
            log.error("Failed to publish the message. {}", request.toString());

            // 打印异常堆栈跟踪，用于调试和排错
            e.printStackTrace();
        }
    }

    /**
     * 发送消息并等待回复的方法，支持重试机制。
     *
     * @param topic      消息要发布的主题，主题是消息路由的标识。
     * @param request    包含要发送的消息的请求对象，提供了消息的具体内容。
     * @return 返回包含回复消息的 CommonTopicResponse 对象。
     */
    public <T> CommonTopicResponse<T> publishWithReply(String topic, CommonTopicRequest request,String gatewaySn) {

//        requestsSubscribe.subscribe(gatewaySn);
        // 初始化重试计数器。
        AtomicInteger time = new AtomicInteger(0);

        // 检查请求对象中是否已设置 Bid（业务唯一标识），若未设置则生成一个随机 UUID。
        boolean hasBid = StringUtils.hasText(request.getBid());
        request.setBid(hasBid ? request.getBid() : UUID.randomUUID().toString());

        // 开始重试循环。
        while (time.getAndIncrement() <= DEFAULT_RETRY_COUNT) {
            // 发布消息到指定主题。
            this.publish(topic, DEFAULT_QOS, request);

            // 从 Chan 实例中获取回复消息，若超时则返回 null。
            CommonTopicResponse<T> receiver = Chan.getInstance(request.getTid(), true).get(request.getTid(), DEFAULT_RETRY_TIMEOUT);

            // 验证回复消息的有效性：确保 Tid 和 Bid 匹配，并且数据类型符合预期。
            if (Objects.nonNull(receiver) && receiver.getTid().equals(request.getTid()) && receiver.getBid().equals(request.getBid())) {

//                requestsSubscribe.unsubscribe(gatewaySn);

                return receiver; // 返回有效的回复消息。
            }

            // 若未设置 Bid，则为每次重试生成一个新的随机 UUID，确保消息唯一性。
            if (!hasBid) {
                request.setBid(UUID.randomUUID().toString());
            }

            // 为每次重试生成一个新的随机 Tid，确保消息唯一性。
            request.setTid(UUID.randomUUID().toString());
        }

        return null;
    }

}