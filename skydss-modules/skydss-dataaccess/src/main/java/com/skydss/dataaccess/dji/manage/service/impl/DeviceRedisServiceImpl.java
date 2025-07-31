package com.skydss.dataaccess.dji.manage.service.impl;

import com.dji.sdk.cloudapi.firmware.OtaProgress;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.dataaccess.component.mqtt.model.EventsReceiver;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.dji.livestream.service.ICapacityCameraService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author sean
 * @version 1.4
 * @date 2023/3/21
 */
@Service
public class DeviceRedisServiceImpl implements IDeviceRedisService {

    @Autowired
    private ICapacityCameraService capacityCameraService;

    @Autowired
    private DjiRedisService djiRedisService;

    @Override
    public Boolean checkDeviceOnline(String sn) {
        String key = RedisConst.DEVICE_ONLINE_PREFIX + sn;
        return djiRedisService.checkExist(key) && djiRedisService.getExpire(key) > 0;
    }

    @Override
    public Optional<DeviceDTO> getDeviceOnline(String sn) {
        return Optional.ofNullable((DeviceDTO) djiRedisService.get(RedisConst.DEVICE_ONLINE_PREFIX + sn));
    }


    /**
     * 使用redisService将设备信息存储到Redis中，并设置过期时间。
     * @param device
     */
    @Override
    public void setDeviceOnline(DeviceDTO device) {
        djiRedisService.setWithExpire(RedisConst.DEVICE_ONLINE_PREFIX + device.getDeviceSn(), device, RedisConst.DEVICE_ALIVE_SECOND);
    }

    @Override
    public Boolean delDeviceOnline(String sn) {
        return djiRedisService.del(RedisConst.DEVICE_ONLINE_PREFIX + sn);
    }

    @Override
    public void setDeviceOsd(String sn, Object data) {
        djiRedisService.setWithExpire(RedisConst.OSD_PREFIX + sn, data, RedisConst.DEVICE_ALIVE_SECOND);

    }

    @Override
    public <T> Optional<T> getDeviceOsd(String sn, Class<T> clazz) {
        return Optional.ofNullable(clazz.cast(djiRedisService.get(RedisConst.OSD_PREFIX + sn)));
    }
    /*@Override
    public <T> Optional<T> getDeviceOsd(String sn, Class<T> clazz) {
        Object value = redisServiceDji.get(RedisConst.OSD_PREFIX + sn);
        if (value instanceof JSONObject) {
            try {
                return Optional.of((T) ((JSONObject) value).toJavaObject(clazz));
            } catch (Exception e) {
                // 处理转换异常
                return Optional.empty();
            }
        }
        return Optional.empty();
    }*/


    @Override
    public Boolean delDeviceOsd(String sn) {
        return djiRedisService.del(RedisConst.OSD_PREFIX + sn);
    }

    @Override
    public void setFirmwareUpgrading(String sn, EventsReceiver<OtaProgress> events) {
        djiRedisService.setWithExpire(RedisConst.FIRMWARE_UPGRADING_PREFIX + sn, events, RedisConst.DEVICE_ALIVE_SECOND * 20);
    }

    @Override
    public Optional<EventsReceiver<OtaProgress>> getFirmwareUpgradingProgress(String sn) {
        return Optional.ofNullable((EventsReceiver<OtaProgress>) djiRedisService.get(RedisConst.FIRMWARE_UPGRADING_PREFIX + sn));
    }

    @Override
    public Boolean delFirmwareUpgrading(String sn) {
        return djiRedisService.del(RedisConst.FIRMWARE_UPGRADING_PREFIX + sn);
    }

    @Override
    public void addEndHmsKeys(String sn, String... keys) {
        djiRedisService.listRPush(RedisConst.HMS_PREFIX + sn, keys);
    }

    @Override
    public Set<String> getAllHmsKeys(String sn) {
        return djiRedisService.listGetAll(RedisConst.HMS_PREFIX + sn).stream()
                .map(String::valueOf).collect(Collectors.toSet());
    }
    @Override
    public Boolean delHmsKeysBySn(String sn) {
        return djiRedisService.del(RedisConst.HMS_PREFIX + sn);
    }

    @Override
    public void gatewayOffline(String gatewaySn) {
        delDeviceOnline(gatewaySn);
        delHmsKeysBySn(gatewaySn);
        capacityCameraService.deleteCapacityCameraByDeviceSn(gatewaySn);
    }

    @Override
    public void subDeviceOffline(String deviceSn) {
        delDeviceOnline(deviceSn);
        delDeviceOsd(deviceSn);
        delHmsKeysBySn(deviceSn);
        capacityCameraService.deleteCapacityCameraByDeviceSn(deviceSn);
    }
}
