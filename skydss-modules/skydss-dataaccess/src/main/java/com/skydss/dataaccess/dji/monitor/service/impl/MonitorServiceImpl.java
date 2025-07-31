package com.skydss.dataaccess.dji.monitor.service.impl;

import com.dji.sdk.cloudapi.device.DeviceDomainEnum;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.monitor.service.IMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MonitorServiceImpl implements IMonitorService {

    @Autowired
    private DjiRedisService djiRedisService;

    @Override
    public void getFlyingList() {

        /*Drone drone = new Drone();
        drone.setName("Matrice 3TD test");
        drone.setSn("Matrice3TDtest");

        LocalDateTime now = LocalDateTime.now().minus(5, ChronoUnit.MINUTES);
        Date fiveMinutesAgo = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        drone.setTakeoffTime(fiveMinutesAgo);
        return List.of(drone);*/
    }

    @Override
    public List<DeviceDTO> getOnlineList(DeviceDomainEnum domain) {

        List<DeviceDTO> onlineDroneList = new ArrayList<>();
        List<DeviceDTO> onlineDockList = new ArrayList<>();

        djiRedisService.keys(RedisConst.DEVICE_ONLINE_PREFIX + "*").forEach(key -> {
            DeviceDTO device = (DeviceDTO) djiRedisService.get(key);
            if (null == device) {
                return;
            }
            if (DeviceDomainEnum.DRONE == device.getDomain()) {
                onlineDroneList.add(device);
            } else if (DeviceDomainEnum.DOCK == device.getDomain()) {
                onlineDockList.add(device);
            }
        });

        if (DeviceDomainEnum.DRONE == domain) {
            return onlineDroneList;
        } else if (DeviceDomainEnum.DOCK == domain) {
            return onlineDockList;
        }
        return null;

    }
}
