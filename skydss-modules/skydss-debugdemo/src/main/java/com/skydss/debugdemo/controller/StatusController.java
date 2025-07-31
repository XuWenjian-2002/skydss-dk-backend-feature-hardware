package com.skydss.debugdemo.controller;

import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsRequest;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 设备拓扑更新
 */
@RestController
@RequestMapping("/status")
public class StatusController {

    @Autowired
    private MqttPublisher mqttPublisher;

    /**
     * 01 设备上线
     * @return
     */
    @GetMapping("/devices_online")
    public TopicRequestsResponse devicesOnline() {

        HashMap<String, Object> data = new HashMap<>();

        // 创建 bind_devices 列表
        List<Map<String, Object>> subDevices = List.of(
                Map.of(
                        "sn", "DJIDRONE789456123",
                        "domain", "0",
                        "type", 91,
                        "sub_type", 0,
                        "index", "A",
                        "device_secret", "930693cbcffb860ebe6d7533e5cf3c35",
                        "nonce", "fd9bae55a6305c615dd699874272df0b",
                        "thing_version", "1.3.1"
                )
        );

        data.put("domain", "3");
        data.put("type", 2);
        data.put("sub_type", 0);
        data.put("device_secret", "afc7c2c4bf7b7e474abfb7c9aa04b7c7");
        data.put("nonce", "e98c0ea99cb4abfe793080e448fabe1f");
        data.put("thing_version", "1.3.1");
        data.put("sub_devices", subDevices);

        TopicRequestsResponse topicRequestsResponse = getTopicRequestsResponse(data,"update_topo");

        return topicRequestsResponse;
    }

    /**
     * 02 子设备下线
     * @return
     */
    @GetMapping("/sub_devices_offline")
    public TopicRequestsResponse subDevicesOffline() {

        HashMap<String, Object> data = new HashMap<>();

        // 创建 bind_devices 列表
        List<Map<String, Object>> subDevices = List.of();

        data.put("domain", "3");
        data.put("type", 2);
        data.put("sub_type", 0);
        data.put("device_secret", "afc7c2c4bf7b7e474abfb7c9aa04b7c7");
        data.put("nonce", "e98c0ea99cb4abfe793080e448fabe1f");
        data.put("thing_version", "1.3.1");
        data.put("sub_devices", subDevices);

        TopicRequestsResponse topicRequestsResponse = getTopicRequestsResponse(data,"update_topo");

        return topicRequestsResponse;
    }

    private TopicRequestsResponse getTopicRequestsResponse(HashMap<String, Object> data,String method) {
        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(UUID.randomUUID().toString())
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod(method)
                .setData(data);

        TopicRequestsResponse topicRequestsResponse = (TopicRequestsResponse) mqttPublisher.publishWithReply("sys/product/DJIDOCK789456123/status", topicRequestsRequest,"DJIDOCK789456123");
        return topicRequestsResponse;
    }
}
