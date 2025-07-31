package com.skydss.dataaccess.dji.livestream.service.impl;

import com.dji.sdk.cloudapi.device.DeviceDomainEnum;
import com.dji.sdk.cloudapi.device.PayloadIndex;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.dji.livestream.model.dto.CapacityCameraDTO;
import com.skydss.dataaccess.dji.livestream.model.receiver.CapacityCameraReceiver;
import com.skydss.dataaccess.dji.livestream.service.ICameraVideoService;
import com.skydss.dataaccess.dji.livestream.service.ICapacityCameraService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDictionaryDTO;
import com.skydss.dataaccess.dji.manage.service.IDeviceDictionaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 摄像头容量服务实现类
 *
 * @author sean.zhou
 * @date 2021/11/19
 * @version 0.1
 */
@Service
public class CapacityCameraServiceImpl implements ICapacityCameraService {

    @Autowired
    private ICameraVideoService cameraVideoService;  // 摄像头视频服务

    @Autowired
    private IDeviceDictionaryService dictionaryService;  // 设备字典服务

    @Autowired
    private DjiRedisService djiRedisService;  // Redis缓存服务

    /**
     * 根据设备SN获取摄像头能力信息
     * @param deviceSn 设备序列号
     * @return 摄像头能力DTO列表
     */
    @Override
    public List<CapacityCameraDTO> getCapacityCameraByDeviceSn(String deviceSn) {
        return djiRedisService.getCacheMapValue(RedisConst.LIVE_CAPACITY, deviceSn);
    }

    /**
     * 根据设备SN删除摄像头能力缓存
     * @param deviceSn 设备序列号
     * @return 删除是否成功
     */
    @Override
    public Boolean deleteCapacityCameraByDeviceSn(String deviceSn) {
        return djiRedisService.hashDel(RedisConst.LIVE_CAPACITY, new String[]{deviceSn});
    }

    /**
     * 保存摄像头能力接收数据到缓存
     * @param capacityCameraReceivers 摄像头容量接收对象列表
     * @param deviceSn 设备序列号
     */
    @Override
    public void saveCapacityCameraReceiverList(List<CapacityCameraReceiver> capacityCameraReceivers, String deviceSn) {
        List<CapacityCameraDTO> capacity = capacityCameraReceivers.stream()
                .map(this::receiver2Dto).collect(Collectors.toList());
        djiRedisService.setCacheMapValue(RedisConst.LIVE_CAPACITY, deviceSn, capacity);
    }

    /**
     * 接收对象转数据传输对象
     * @param receiver 摄像头能力接收对象
     * @return 转换后的摄像头能力DTO
     */
    public CapacityCameraDTO receiver2Dto(CapacityCameraReceiver receiver) {
        CapacityCameraDTO.CapacityCameraDTOBuilder builder = CapacityCameraDTO.builder();
        if (receiver == null) {
            return builder.build();
        }
        PayloadIndex cameraIndex = receiver.getCameraIndex();

        // 通过设备字典服务获取设备名称（基于负载类型和子类型）
        Optional<DeviceDictionaryDTO> dictionaryOpt = dictionaryService.getOneDictionaryInfoByTypeSubType(
                DeviceDomainEnum.PAYLOAD.getDomain(),
                cameraIndex.getType().getType(),
                cameraIndex.getSubType().getSubType());
        dictionaryOpt.ifPresent(dictionary -> builder.name(dictionary.getDeviceName()));

        return builder
                .id(UUID.randomUUID().toString())  // 生成唯一ID
                .videosList(receiver.getVideoList()
                        .stream()
                        .map(cameraVideoService::receiver2Dto)  // 转换视频数据
                        .filter(Objects::nonNull)  // 过滤空值
                        .collect(Collectors.toList()))
                .index(receiver.getCameraIndex().toString())  // 设置摄像头索引
                .build();
    }
}