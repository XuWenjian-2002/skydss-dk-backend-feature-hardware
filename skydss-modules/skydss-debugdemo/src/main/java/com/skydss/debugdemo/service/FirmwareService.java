package com.skydss.debugdemo.service;

import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import com.skydss.debugdemo.component.mqtt.MqttReply;
import com.skydss.debugdemo.component.mqtt.common.ChannelName;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsRequest;
import com.skydss.debugdemo.component.mqtt.model.TopicServicesRequest;
import com.skydss.debugdemo.component.mqtt.model.TopicServicesResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class FirmwareService {

    @Autowired
    private MqttPublisher mqttPublisher;

    /**
     * 发起日志文件上传
     * @param request  data
     * @param headers   The headers for a {@link Message}.
     * @return events_reply
     */
    @ServiceActivator(inputChannel = ChannelName.INBOUND_SERVICES_OTA_CREATE, outputChannel = ChannelName.OUTBOUND_SERVICES)
    public TopicServicesResponse<MqttReply> otaCreate(
            TopicServicesRequest request, MessageHeaders headers) {

        System.out.println("FirmwareService.otaCreate");

        HashMap<String, Object> data = new HashMap<>();

        data.put("result", 0);
        data.put("output", Map.of("status", "in_progress")
        );

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(request.getBid())
                .setTid(request.getTid())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod("ota_create")
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/services_reply", 0,topicRequestsRequest);

        return null;
    }


}
