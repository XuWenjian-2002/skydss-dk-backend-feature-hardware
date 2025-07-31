package com.skydss.debugdemo.controller;

import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import com.skydss.debugdemo.component.mqtt.model.DockModeCodeEnum;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsRequest;
import com.skydss.debugdemo.service.DevicePropertyService;
import com.skydss.debugdemo.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 设备属性
 */
@Slf4j
@RestController
@RequestMapping("/deviceProperty")
public class DevicePropertyController {

    @Autowired
    private MqttPublisher mqttPublisher;

    @Autowired
    private DevicePropertyService devicePropertyService;

    private static final long INTERVAL = 2000;

    private Timer timerDock; // 将 Timer 声明为成员变量

    private Timer timerDrone; // 将 Timer 声明为成员变量

    // 在类中新增航线点集合
    private List<HashMap<String, Object>> routePoints = new ArrayList<>();

    /**
     * 设备属性推送-定频数据-Dock
     *
     * @return
     */
    @GetMapping("/osdDock")
    public String osdDock() {

        devicePropertyService.startOsdDock(DockModeCodeEnum.IDLE);
        return "OK";
    }

    /**
     * 设备属性推送-定频数据-Drone
     *
     * @return
     */
    @GetMapping("/osdDrone")
    public String osdDrone() throws IOException {

        // 读取基础数据（包含所有字段）
        final HashMap<String, Object> baseData = (HashMap<String, Object>) JsonUtil.readJsonFileToHashMap("data/osddata-DJIDRONE789456123.json");

        // 起点和终点
        double startHeight = 300.0, startLatitude = 23.808734754, startLongitude = 108.2204118284;
        double endHeight = 300.0, endLatitude = 22.5769156186, endLongitude = 108.2080563337;

        // 生成100个点
        generateRoutePoints(startLatitude, startLongitude, startHeight, endLatitude, endLongitude, endHeight, 6000);

        final int[] index = {0}; // 当前推送点索引

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(UUID.randomUUID().toString())
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123");

        timerDrone = new Timer(); // 初始化 Timer
        timerDrone.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (index[0] >= routePoints.size()) {
                    index[0] = 0; // 循环回起点
                }

                // 拷贝基础数据
                HashMap<String, Object> dynamicData = new HashMap<>(baseData);

                // 替换动态字段
                Map<String, Object> currentPoint = routePoints.get(index[0]);
                dynamicData.put("latitude", currentPoint.get("latitude"));
                dynamicData.put("longitude", currentPoint.get("longitude"));
                dynamicData.put("height", currentPoint.get("height"));

                topicRequestsRequest.setData(dynamicData);
                mqttPublisher.publish("thing/product/DJIDRONE789456123/osd", 0, topicRequestsRequest);
                index[0]++;
            }
        }, 0, INTERVAL); // 每两秒推送一次

        return "OK";
    }



    /**
     * 设备属性推送-定频数据-Drone
     *
     * @return
     */
    /*@GetMapping("/osdDrone")
    public String osdDrone() throws IOException {

        // 读取基础数据（包含所有字段）
        final HashMap<String, Object> baseData = (HashMap<String, Object>) JsonUtil.readJsonFileToHashMap("data/osddata-DJIDRONE789456123.json");

        // 定义两个点
        final HashMap<String, Object> pointA = new HashMap<>();
        pointA.put("latitude", 23.808734754);
        pointA.put("longitude", 108.2204118284);
        pointA.put("height", 300.0);

        final HashMap<String, Object> pointB = new HashMap<>();
        pointB.put("latitude", 22.5769156186);
        pointB.put("longitude", 108.2080563337);
        pointB.put("height", 300.0);

        final int[] index = {0}; // 当前推送点索引：0 -> A, 1 -> B

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(UUID.randomUUID().toString())
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123");

        timerDrone = new Timer(); // 初始化 Timer
        timerDrone.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                // 拷贝基础数据
                HashMap<String, Object> dynamicData = new HashMap<>(baseData);

                // 替换动态字段，根据 index 切换点
                Map<String, Object> currentPoint = (index[0] == 0) ? pointA : pointB;
               *//* dynamicData.put("latitude", currentPoint.get("latitude"));
                dynamicData.put("longitude", currentPoint.get("longitude"));
                dynamicData.put("height", currentPoint.get("height"));*//*

                dynamicData.put("latitude", 22.5769156186);
                dynamicData.put("longitude", 108.2080563337);
                dynamicData.put("height", 300.0);

                topicRequestsRequest.setData(dynamicData);
                mqttPublisher.publish("thing/product/DJIDRONE789456123/osd", 0, topicRequestsRequest);

                // 切换到另一个点
                index[0] = (index[0] + 1) % 2;
            }
        }, 0, INTERVAL); // 每两秒推送一次

        return "OK";
    }*/


    /**
     * 停止OsdDock定时任务
     */
    @GetMapping("/osdDock/stop")
    public String stopOsdDock() {
        devicePropertyService.stopOsdDock();
        return "定时任务已停止";
    }

    /**
     * 停止OsdDrone定时任务
     */
    @GetMapping("/osdDrone/stop")
    public String stopOsdDrone() {
        if (timerDrone != null) {
            timerDrone.cancel();
            timerDrone = null; // 重置 Timer 引用
        }
        return "定时任务已停止";
    }

    /**
     * 设备属性推送-状态数据-Dock
     * live_capacity
     * 会保存live_capacity到redis
     * @return
     */
    @GetMapping("/stateDock")
    public String stateDock() {

        HashMap<String, Object> data = new HashMap<>();
        try {
            data = (HashMap<String, Object>) JsonUtil.readJsonFileToHashMap("data/statedata-DJIDOCK789456123-live_capacity.json");
        } catch (IOException e) {
            log.error("Failed to read data.json file: {}", e.getMessage(), e);
        }

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(UUID.randomUUID().toString())
                .setTid(UUID.randomUUID().toString())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/state", 0, topicRequestsRequest);

        return "OK";
    }

    /**
     * 生成航线点（线性插值）
     *
     * @param startLat    起点纬度
     * @param startLon    起点经度
     * @param startHeight 起点高度
     * @param endLat      终点纬度
     * @param endLon      终点经度
     * @param endHeight   终点高度
     * @param pointCount  点的数量
     */
    private void generateRoutePoints(double startLat, double startLon, double startHeight,
                                     double endLat, double endLon, double endHeight, int pointCount) {
        routePoints.clear();

        // 使用 BigDecimal 避免浮点精度问题
        BigDecimal latStart = BigDecimal.valueOf(startLat);
        BigDecimal lonStart = BigDecimal.valueOf(startLon);
        BigDecimal heightStart = BigDecimal.valueOf(startHeight);

        BigDecimal latEnd = BigDecimal.valueOf(endLat);
        BigDecimal lonEnd = BigDecimal.valueOf(endLon);
        BigDecimal heightEnd = BigDecimal.valueOf(endHeight);

        BigDecimal steps = BigDecimal.valueOf(pointCount - 1);

        BigDecimal latStep = latEnd.subtract(latStart).divide(steps, 10, RoundingMode.HALF_UP);
        BigDecimal lonStep = lonEnd.subtract(lonStart).divide(steps, 10, RoundingMode.HALF_UP);
        BigDecimal heightStep = heightEnd.subtract(heightStart).divide(steps, 10, RoundingMode.HALF_UP);

        for (int i = 0; i < pointCount; i++) {
            BigDecimal index = BigDecimal.valueOf(i);

            // 计算当前点的经纬度和高度，保留 9 位小数
            BigDecimal latitude = latStart.add(latStep.multiply(index)).setScale(9, RoundingMode.HALF_UP);
            BigDecimal longitude = lonStart.add(lonStep.multiply(index)).setScale(9, RoundingMode.HALF_UP);
            BigDecimal height = heightStart.add(heightStep.multiply(index)).setScale(9, RoundingMode.HALF_UP);

            HashMap<String, Object> point = new HashMap<>();
            point.put("latitude", latitude.doubleValue());
            point.put("longitude", longitude.doubleValue());
            point.put("height", height.doubleValue());

            routePoints.add(point);
        }

    }
}
