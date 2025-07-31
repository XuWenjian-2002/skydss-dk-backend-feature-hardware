package com.skydss.dataaccess.dji.livestream.service.impl;

import com.dji.sdk.cloudapi.livestream.DockLivestreamAbilityUpdate;
import com.dji.sdk.cloudapi.livestream.RcLivestreamAbilityUpdate;
import com.dji.sdk.cloudapi.livestream.api.AbstractLivestreamService;
import com.dji.sdk.mqtt.state.TopicStateRequest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccess.dji.livestream.model.receiver.CapacityDeviceReceiver;
import com.skydss.dataaccess.dji.livestream.service.ICapacityCameraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * SDK直播服务类，继承自AbstractLivestreamService，提供了处理直播能力更新的具体实现
 */
@Service
public class SDKLivestreamService extends AbstractLivestreamService {

    // 自动注入容量摄像头服务接口，用于后续保存摄像头容量信息
    @Autowired
    private ICapacityCameraService capacityCameraService;

    // 自动注入ObjectMapper，用于JSON与对象之间的转换
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 处理机场直播能力更新的方法
     * 监听到 MQTT 通道 inboundStateDockLiveCapacity 消息时，执行该方法
     *
     * @param request 包含码头直播能力更新数据的请求对象
     * @param headers 消息头，包含额外的元数据
     */
    @Override
    public void dockLivestreamAbilityUpdate(TopicStateRequest<DockLivestreamAbilityUpdate> request, MessageHeaders headers) {
        // 保存直播能力信息
        saveLiveCapacity(request.getData().getLiveCapacity().getDeviceList());
    }

    /**
     * 处理遥控器直播能力更新的方法
     * 监听到 MQTT 通道 inboundStateRcLiveCapacity 消息时，执行该方法
     *
     * @param request 包含遥控器直播能力更新数据的请求对象
     * @param headers 消息头，包含额外的元数据
     */
    @Override
    public void rcLivestreamAbilityUpdate(TopicStateRequest<RcLivestreamAbilityUpdate> request, MessageHeaders headers) {
        // 保存直播能力信息
        saveLiveCapacity(request.getData().getLiveCapacity().getDeviceList());
    }

    /**
     * 保存直播容量信息的私有方法
     *
     * @param data 包含设备信息的数据对象
     */
    private void saveLiveCapacity(Object data) {
        // 将传入的数据转换为CapacityDeviceReceiver列表
        List<CapacityDeviceReceiver> devices = objectMapper.convertValue(
                data, new TypeReference<List<CapacityDeviceReceiver>>() {});
        // 遍历设备列表，保存每个设备的容量信息
        for (CapacityDeviceReceiver capacityDeviceReceiver : devices) {
            capacityCameraService.saveCapacityCameraReceiverList(
                    capacityDeviceReceiver.getCameraList(), capacityDeviceReceiver.getSn());
        }
    }
}
