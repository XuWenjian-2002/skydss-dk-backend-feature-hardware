package com.skydss.debugdemo.service;

import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import com.skydss.debugdemo.component.mqtt.model.DockModeCodeEnum;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsRequest;
import com.skydss.debugdemo.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

@Slf4j
@Service
public class DevicePropertyService {
    @Autowired
    private MqttPublisher mqttPublisher;

    private static final long INTERVAL = 2000;

    private Timer timerDock;

    public void startOsdDock(DockModeCodeEnum dockModeCodeEnum) {
        HashMap<String, Object> data = new HashMap<>();
        try {
            data = (HashMap<String, Object>) JsonUtil.readJsonFileToHashMap("data/osddata-DJIDOCK789456123.json");
        } catch (IOException e) {
            log.error("Failed to read data.json file: {}", e.getMessage(), e);
        }

        data.put("mode_code", dockModeCodeEnum.getCode());

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(UUID.randomUUID().toString())
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setData(data);

        timerDock = new Timer(); // 初始化 Timer
        timerDock.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                mqttPublisher.publish("thing/product/DJIDOCK789456123/osd", 0,topicRequestsRequest);
            }
        }, 0, INTERVAL);
    }

    public void stopOsdDock() {
        if (timerDock != null) {
            timerDock.cancel();
            timerDock = null; // 重置 Timer 引用
        }
    }

    public void stateDock(DockModeCodeEnum dockModeCodeEnum) {
        HashMap<String, Object> data = new HashMap<>();
        try {
            data = (HashMap<String, Object>) JsonUtil.readJsonFileToHashMap("data/statedata-DJIDOCK789456123-remote_debug.json");
        } catch (IOException e) {
            log.error("Failed to read data.json file: {}", e.getMessage(), e);
        }
        data.put("mode_code", dockModeCodeEnum.getCode());

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(UUID.randomUUID().toString())
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/state", 0,topicRequestsRequest);

    }
}
