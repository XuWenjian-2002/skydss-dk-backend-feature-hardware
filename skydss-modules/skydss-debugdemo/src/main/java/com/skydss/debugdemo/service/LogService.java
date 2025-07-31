package com.skydss.debugdemo.service;

import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import com.skydss.debugdemo.component.mqtt.MqttReply;
import com.skydss.debugdemo.component.mqtt.common.ChannelName;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsRequest;
import com.skydss.debugdemo.component.mqtt.model.TopicServicesRequest;
import com.skydss.debugdemo.component.mqtt.model.TopicServicesResponse;
import com.skydss.debugdemo.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;

@Slf4j
@Service
public class LogService {

    @Autowired
    private MqttPublisher mqttPublisher;

    /**
     * 获取设备可上传的文件列表
     * @param request  data
     * @param headers   The headers for a {@link Message}.
     * @return events_reply
     */
    @ServiceActivator(inputChannel = ChannelName.INBOUND_SERVICES_FILEUPLOAD_LIST, outputChannel = ChannelName.OUTBOUND_SERVICES)
    public TopicServicesResponse<MqttReply> fileuploadList(
            TopicServicesRequest request, MessageHeaders headers) {

        System.out.println("LogService.fileuploadList");

        HashMap<String, Object> data = new HashMap<>();
        try {
            data = (HashMap<String, Object>) JsonUtil.readJsonFileToHashMap("data/fileupload_list_reply-DJIDOCK789456123.json");
        } catch (IOException e) {
            log.error("Failed to read data.json file: {}", e.getMessage(), e);
        }

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(request.getBid())
                .setTid(request.getTid())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod("fileupload_list")
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/services_reply", 0,topicRequestsRequest);

        return null;
    }

    /**
     * 发起日志文件上传
     * @param request  data
     * @param headers   The headers for a {@link Message}.
     * @return events_reply
     */
    @ServiceActivator(inputChannel = ChannelName.INBOUND_SERVICES_FILEUPLOAD_START, outputChannel = ChannelName.OUTBOUND_SERVICES)
    public TopicServicesResponse<MqttReply> fileuploadStart(
            TopicServicesRequest request, MessageHeaders headers) {

        System.out.println("LogService.fileuploadStart");

        HashMap<String, Object> data = new HashMap<>();

        data.put("result", 0);

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(request.getBid())
                .setTid(request.getTid())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod("fileupload_start")
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/services_reply", 0,topicRequestsRequest);

        return null;
    }

    /**
     * 上传状态更新
     * @param request  data
     * @param headers   The headers for a {@link Message}.
     * @return events_reply
     */
    @ServiceActivator(inputChannel = ChannelName.INBOUND_SERVICES_FILEUPLOAD_UPDATE, outputChannel = ChannelName.OUTBOUND_SERVICES)
    public TopicServicesResponse<MqttReply> fileuploadUpdate(
            TopicServicesRequest request, MessageHeaders headers) {

        System.out.println("LogService.fileuploadUpdate");

        HashMap<String, Object> data = new HashMap<>();

        data.put("result", 0);

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(request.getBid())
                .setTid(request.getTid())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod("fileupload_start")
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/services_reply", 0,topicRequestsRequest);

        return null;
    }
}
