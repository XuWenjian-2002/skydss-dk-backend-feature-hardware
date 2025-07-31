package com.skydss.debugdemo.controller;

import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 固件升级 设备→server
 */
@Slf4j
@RestController
@RequestMapping("/firmware")
public class FirmwareController {

    @Autowired
    private MqttPublisher mqttPublisher;

    /**
     * 固件升级进度通知
     * @return
     */
    @GetMapping("/otaProgress")
    public String otaProgress() {

        HashMap<String, Object> data = new HashMap<>();

        data.put("result", 0);
        data.put("output",
                Map.of("status", "in_progress",
                        "progress",Map.of(
                                "percent", 50,
                                "current_step",2
                        ))
                );

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(UUID.randomUUID().toString())
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod("ota_progress")
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/events", 0,topicRequestsRequest);

        return "OK";
    }

}
