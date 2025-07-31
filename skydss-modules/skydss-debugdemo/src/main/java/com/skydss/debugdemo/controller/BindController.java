package com.skydss.debugdemo.controller;

import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsRequest;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 机场上云
 */
@RestController
@RequestMapping("/bind")
public class BindController {

    @Autowired
    private MqttPublisher mqttPublisher;

    /**
     * 01获取配置
     * @return
     */
    @GetMapping("/config")
    public TopicRequestsResponse config() {

        HashMap data = new HashMap();
        data.put("config_scope", "product");
        data.put("config_type", "json");

        TopicRequestsResponse topicRequestsResponse = getTopicRequestsResponse(data,"config");

        return topicRequestsResponse;
    }

    /**
     * 02获取设备绑定信息
     * @return
     */
    @GetMapping("/airport_bind_status")
    public TopicRequestsResponse airport_bind_status() {

        HashMap data = new HashMap();
        // 更新 data 内容
        data.put("devices", List.of(
                Map.of("sn", "DJIDRONE789456123"),
                Map.of("sn", "DJIDOCK789456123")
        ));

        TopicRequestsResponse topicRequestsResponse = getTopicRequestsResponse(data,"airport_bind_status");

        return topicRequestsResponse;
    }

    /**
     * 03请求设备绑定码对应的组织信息
     * @return
     */
    @GetMapping("/airport_organization_get")
    public TopicRequestsResponse airport_organization_get() {

        HashMap data = new HashMap();
        data.put("device_binding_code", "djitest");
        data.put("organization_id", "skydss");

        TopicRequestsResponse topicRequestsResponse = getTopicRequestsResponse(data,"airport_organization_get");

        return topicRequestsResponse;
    }

    /**
     * 04通过设备绑定码将设备绑定到对应组织
     * @return
     */
    @GetMapping("/airport_organization_bind")
    public TopicRequestsResponse airport_organization_bind() {

        HashMap<String, Object> data = new HashMap<>();

        // 创建 bind_devices 列表
        List<Map<String, Object>> bindDevices = List.of(
                Map.of(
                        "device_binding_code", "djitest",
                        "device_callsign", "test01",
                        "device_model_key", "3-2-0",
                        "organization_id", "skydss",
                        "sn", "DJIDOCK789456123"
                ),
                Map.of(
                        "device_binding_code", "djitest",
                        "device_callsign", "test01",
                        "device_model_key", "0-91-0",
                        "organization_id", "skydss",
                        "sn", "DJIDRONE789456123"
                )
        );

        data.put("bind_devices", bindDevices);

        TopicRequestsResponse topicRequestsResponse = getTopicRequestsResponse(data,"airport_organization_bind");

        return topicRequestsResponse;
    }

    /**
     * 05通过设备绑定码将设备绑定到对应组织（POST请求）
     *
     * @param request 前端传入的请求体，包含 bind_devices 列表
     * @return TopicRequestsResponse
     */
    @PostMapping("/airport_organization_bind")
    public TopicRequestsResponse airportOrganizationBind(@RequestBody Map<String, List<Map<String, Object>>> request) {
        // 提取 bind_devices
        List<Map<String, Object>> bindDevices = request.get("bind_devices");

        // 校验参数是否为空
        if (bindDevices == null || bindDevices.isEmpty()) {
            throw new IllegalArgumentException("bind_devices 参数不能为空");
        }

        HashMap<String, Object> data = new HashMap<>();
        data.put("bind_devices", bindDevices);

        return getTopicRequestsResponse(data, "airport_organization_bind");
    }


    private TopicRequestsResponse getTopicRequestsResponse(HashMap<String, Object> data,String method) {
        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(UUID.randomUUID().toString())
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod(method)
                .setData(data);

        TopicRequestsResponse topicRequestsResponse = (TopicRequestsResponse) mqttPublisher.publishWithReply("thing/product/DJIDOCK789456123/requests", topicRequestsRequest,"DJIDOCK789456123");
        return topicRequestsResponse;
    }
}
