package com.skydss.dataaccess.component;

import com.dji.sdk.cloudapi.device.DeviceDomainEnum;
import com.dji.sdk.cloudapi.device.OsdDock;
import com.dji.sdk.cloudapi.device.OsdDockDrone;
import com.dji.sdk.mqtt.IMqttTopicService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.component.websocket.WebSocket;
import com.skydss.dataaccess.component.websocket.model.WebSocketMessage;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.vo.AircraftVo;
import com.skydss.dataaccess.dji.manage.model.vo.AirportVo;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import com.skydss.dataaccess.dji.manage.service.IDeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author yuejh
 * @date 2025/3/5 14:08
 * @version 0.1
 */
@Component
@Slf4j
public class GlobalScheduleService {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private IMqttTopicService topicService;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private DjiRedisService djiRedisService;

    @Autowired
    private WebSocket webSocket;

    @Autowired
    private IDeviceRedisService deviceRedisService;

    /**
     * 每30秒检查一次设备状态。建议使用cache。
     * 如果过期时间小于等于30秒，获取对应的DeviceDTO对象。根据设备类型调用subDeviceOffline或gatewayOffline方法。
     */
    @Scheduled(initialDelay = 5, fixedRate = 10, timeUnit = TimeUnit.SECONDS)
    private void deviceStatusListen() {
        int start = RedisConst.DEVICE_ONLINE_PREFIX.length();

        List<AircraftVo> aircrafts = new ArrayList<>();
        List<AirportVo> airports = new ArrayList<>();

        djiRedisService.keys(RedisConst.DEVICE_ONLINE_PREFIX + "*").forEach(key -> {
            long expire = djiRedisService.getExpire(key);
            System.out.println("key: " + key + ", expire: " + expire);
            if (expire <= 30) {
                DeviceDTO device = (DeviceDTO) djiRedisService.get(key);
                if (null == device) {
                    return;
                }
                System.out.println("device.getDomain()" + device.getDomain());
                if (DeviceDomainEnum.DRONE == device.getDomain()) {
                    deviceService.subDeviceOffline(key.substring(start));
                } else {
                    deviceService.gatewayOffline(key.substring(start));
                }
                djiRedisService.del(key);
            } else {
                DeviceDTO deviceDTO = (DeviceDTO) djiRedisService.get(key);
                String deviceSn = deviceDTO.getDeviceSn();
                if (DeviceDomainEnum.DRONE == deviceDTO.getDomain()) {
                    AircraftVo aircraft = new AircraftVo();
                    aircraft.setSn(deviceSn);
                    aircraft.setParentSn(deviceDTO.getParentSn());
                    Optional<OsdDockDrone> deviceOsd = deviceRedisService.getDeviceOsd(deviceSn, OsdDockDrone.class);
                    if (!deviceOsd.isEmpty()) {
                        OsdDockDrone osdDockDrone = deviceOsd.get();
                        aircraft.setLongitude(osdDockDrone.getLongitude());
                        aircraft.setLatitude(osdDockDrone.getLatitude());
                        aircraft.setHeight(osdDockDrone.getHeight());
                    }
                    aircrafts.add(aircraft);

                } else if (DeviceDomainEnum.DOCK == deviceDTO.getDomain()) {
                    Optional<OsdDock> deviceOsd = deviceRedisService.getDeviceOsd(deviceSn, OsdDock.class);
                    AirportVo airport = new AirportVo();
                    airport.setSn(deviceSn);
                    if (!deviceOsd.isEmpty()) {
                        OsdDock osdDock = deviceOsd.get();
                        airport.setLatitude(osdDock.getLatitude());
                        airport.setLongitude(osdDock.getLongitude());
                    }
                    airports.add(airport);
                }
            }
        });

        HashMap<String, Object> map = new HashMap<>();
        map.put("aircrafts", aircrafts);
        map.put("airports", airports);

        WebSocketMessage webSocketMessage = new WebSocketMessage("onlineDevices", map);
        try {
            webSocket.sendMessage(mapper.writeValueAsString(webSocketMessage));
        } catch (JsonProcessingException e) {
            log.error("webSocket.sendMessage: {}", e.getMessage());
        }

        log.info("Subscriptions: {}", Arrays.toString(topicService.getSubscribedTopic()));
    }

}