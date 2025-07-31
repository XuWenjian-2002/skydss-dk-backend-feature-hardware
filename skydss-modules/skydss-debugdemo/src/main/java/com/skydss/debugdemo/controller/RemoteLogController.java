package com.skydss.debugdemo.controller;

import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsRequest;
import com.skydss.debugdemo.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.HashMap;
import java.util.UUID;

/**
 * 远程日志 设备→server
 */
@Slf4j
@RestController
@RequestMapping("/remoteLog")
public class RemoteLogController {

    @Autowired
    private MqttPublisher mqttPublisher;


    /**
     * 文件上传进度通知
     * @return
     */
    @GetMapping("/fileuploadProgress")
    public String fileuploadProgress() {

        HashMap<String, Object> data = new HashMap<>();
        try {
            data = (HashMap<String, Object>) JsonUtil.readJsonFileToHashMap("data/fileupload_progress-DJIDOCK789456123.json");
        } catch (IOException e) {
            log.error("Failed to read data.json file: {}", e.getMessage(), e);
        }

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid("eefa03ab-de10-4485-87a3-a4f76850ebf4")
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod("fileupload_progress")
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/events", 0,topicRequestsRequest);

        return "OK";
    }

}
