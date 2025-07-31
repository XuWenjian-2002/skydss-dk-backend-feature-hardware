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
 * 远程调试 设备→server
 */
@Slf4j
@RestController
@RequestMapping("/remoteDebug")
public class RemoteDebugController {

    @Autowired
    private MqttPublisher mqttPublisher;


    /**
     * 强制关舱盖进度
     * @return
     */
    @GetMapping("/coverForceClose")
    public String coverForceClose() {

        HashMap<String, Object> data = new HashMap<>();

        data.put("result", 0);
        data.put("output",
                Map.of("status", "in_progress",
                        "progress",Map.of(
                                "percent", 50
                        ))
        );

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(UUID.randomUUID().toString())
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod("cover_force_close")
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/events", 0,topicRequestsRequest);

        return "OK";
    }

}
