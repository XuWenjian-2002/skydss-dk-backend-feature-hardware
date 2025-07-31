package com.skydss.dataaccess.dji.control.service.impl;

import com.dji.sdk.cloudapi.control.FlyToPointRequest;
import com.dji.sdk.cloudapi.control.FlyToPointUpdateRequest;
import com.dji.sdk.cloudapi.control.PayloadAuthorityGrabRequest;
import com.dji.sdk.cloudapi.control.TakeoffToPointRequest;
import com.dji.sdk.cloudapi.control.api.AbstractControlService;
import com.dji.sdk.cloudapi.device.DockModeCodeEnum;
import com.dji.sdk.cloudapi.device.DroneModeCodeEnum;
import com.dji.sdk.cloudapi.device.PayloadIndex;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.exception.CloudSDKErrorEnum;
import com.dji.sdk.mqtt.services.ServicesReplyData;
import com.dji.sdk.mqtt.services.TopicServicesResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccess.dji.control.model.enums.DroneAuthorityEnum;
import com.skydss.dataaccess.dji.control.model.param.*;
import com.skydss.dataaccess.dji.control.service.IControlService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.service.IDevicePayloadService;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import com.skydss.dataaccess.dji.manage.service.IDeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * @version 1.2
 */
@Service
@Slf4j
public class ControlServiceImpl implements IControlService {

/*
    @Autowired
    private IWebSocketMessageService webSocketMessageService;
*/

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private IDeviceRedisService deviceRedisService;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private IDevicePayloadService devicePayloadService;

    @Autowired
    private AbstractControlService abstractControlService;

    /**
     * 控制无人机一键起飞
     * @param sn 设备序列号
     * @param param 起飞到指定点所需的参数，包括目标位置、速度等
     * @return 操作结果封装对象，包含成功/失败状态和错误信息
     */
    @Override
    public HttpResultResponse takeoffToPoint(String sn, TakeoffToPointParam param) {
        // 检查起飞条件，确保无人机可以安全起飞
        checkTakeoffCondition(sn);

        // 为参数设置一个唯一的飞行ID，用于跟踪和管理飞行任务
        param.setFlightId(UUID.randomUUID().toString());

        // 调用SDK抽象控制服务的 一键起飞方法
        TopicServicesResponse<ServicesReplyData> response = abstractControlService.takeoffToPoint(
                SDKManager.getDeviceSDK(sn),
                mapper.convertValue(param, TakeoffToPointRequest.class));

        ServicesReplyData reply = response.getData();
        return reply.getResult().isSuccess() ?
                HttpResultResponse.success()
                : HttpResultResponse.error("The drone failed to take off. " + reply.getResult());
    }

    /**
     * 控制飞机flyto 飞向目标点
     * @param sn 设备序列号
     * @param param 飞向目标点所需的参数，包括目标位置、速度等
     * @return 操作结果封装对象，包含成功/失败状态和错误信息
     */
    @Override
    public HttpResultResponse flyToPoint(String sn, FlyToPointParam param) {
        // 检查飞行条件是否满足，如果不满足会抛出异常。
        checkFlyToCondition(sn);

        // 为飞行任务生成唯一的飞行ID，并设置到参数对象中。
        param.setFlyToId(UUID.randomUUID().toString());

        // 调用SDK抽象控制服务的 flyToPoint 方法，执行飞行到目标点的操作。
        TopicServicesResponse<ServicesReplyData> response = abstractControlService.flyToPoint(
                SDKManager.getDeviceSDK(sn), mapper.convertValue(param, FlyToPointRequest.class));

        // 获取服务返回的数据部分。
        ServicesReplyData reply = response.getData();

        // 根据返回结果判断飞行操作是否成功，并返回相应的 HTTP 响应。
        return reply.getResult().isSuccess() ?
                HttpResultResponse.success()
                : HttpResultResponse.error("Flying to the target point failed. " + reply.getResult());
    }

    /**
     * 更新 flyto 目标点
     * @param sn 设备序列号
     * @param param 更新 flyto 目标点所需的参数，包括目标位置、速度等
     * @return 操作结果封装对象，包含成功/失败状态和错误信息
     */
    @Override
    public HttpResultResponse flyToPointUpdate(String sn, FlyToPointParamUpdate param) {
        // 检查飞行条件是否满足，如果不满足会抛出异常。
        checkFlyToCondition(sn);

        // 为飞行任务生成唯一的飞行ID，并设置到参数对象中。
        //param.setFlyToId(UUID.randomUUID().toString());

        // 调用SDK抽象控制服务的 flyToPoint 方法，执行飞行到目标点的操作。
        TopicServicesResponse<ServicesReplyData> response = abstractControlService.flyToPointUpdate(
                SDKManager.getDeviceSDK(sn), mapper.convertValue(param, FlyToPointUpdateRequest.class));

        // 获取服务返回的数据部分。
        ServicesReplyData reply = response.getData();

        // 根据返回结果判断飞行操作是否成功，并返回相应的 HTTP 响应。
        return reply.getResult().isSuccess() ?
                HttpResultResponse.success()
                : HttpResultResponse.error("Flying to the target point failed to update. " + reply.getResult());
    }

    /**
     * 结束 flyto 飞向目标点任务
     * @param sn 设备序列号
     * @return 操作结果封装对象，包含成功/失败状态和错误信息
     */
    @Override
    public HttpResultResponse flyToPointStop(String sn) {
        // 调用SDK抽象控制服务的 flyToPointStop 方法，结束飞向目标点的任务。
        TopicServicesResponse<ServicesReplyData> response = abstractControlService.flyToPointStop(SDKManager.getDeviceSDK(sn));
        ServicesReplyData reply = response.getData();

        return reply.getResult().isSuccess() ?
                HttpResultResponse.success()
                : HttpResultResponse.error("The drone flying to the target point failed to stop. " + reply.getResult());
    }

    /**
     * 负载控制通用方法
     *
     * @param param 载荷命令参数对象，包含要执行的命令和相关数据
     * @return 根据服务响应，返回一个表示成功或错误的HTTP结果响应对象
     * @throws Exception 如果命令执行过程中发生错误，抛出异常
     */
    @Override
    public HttpResultResponse payloadCommands(PayloadCommandsParam param) throws Exception {
        // 实例化指定类，并调用其checkCondition方法进行条件检查
        param.getCmd()//获取命令枚举对象。
                .getClazz()//调用 getClazz() 获取与命令关联的类。
                .getDeclaredConstructor(DronePayloadParam.class)//使用反射机制获取该类的构造函数，并传入 DronePayloadParam 类型的参数实例化对象。
                .newInstance(param.getData())//实例化对象
                .checkCondition(param.getSn());//调用实例化的对象的 checkCondition 方法，传入序列号 sn 进行条件检查。

        // 调用SDK的载荷控制方法，执行具体命令
        TopicServicesResponse<ServicesReplyData> response = abstractControlService.payloadControl(
                SDKManager.getDeviceSDK(param.getSn()),
                param.getCmd().getCmd(),
                mapper.convertValue(
                        param.getData(),
                        param.getCmd().getCmd().getClazz())
        );

        // 获取服务响应数据
        ServicesReplyData serviceReply = response.getData();
        // 根据服务响应结果，构建并返回相应的HTTP结果响应对象
        return serviceReply.getResult().isSuccess() ?
                HttpResultResponse.success()
                : HttpResultResponse.error(serviceReply.getResult());
    }

    /**
     * 飞行控制权抢夺或负载控制权抢夺
     * @param sn 设备序列号
     * @param authority 控制类型（飞行或负载）
     * @param param 负载参数（仅在authority为PAYLOAD时有效）
     * @return 操作结果封装对象，包含成功/失败状态和错误信息
     */
    @Override
    public HttpResultResponse seizeAuthority(String sn, DroneAuthorityEnum authority, DronePayloadParam param) {
        TopicServicesResponse<ServicesReplyData> response;
        switch (authority) {
            // 处理飞行控制权抢夺逻辑
            case FLIGHT:
                //检查是否拥有飞行控制权
                if (deviceService.checkAuthorityFlight(sn)) {
                    return HttpResultResponse.success();
                }
                // 飞行控制权抢夺
                response = abstractControlService.flightAuthorityGrab(SDKManager.getDeviceSDK(sn));
                break;
            // 处理负载控制权抢夺逻辑
            case PAYLOAD:
                if (checkPayloadAuthority(sn, param.getPayloadIndex())) {
                    return HttpResultResponse.success();
                }
                // 负载控制权抢夺
                response = abstractControlService.payloadAuthorityGrab(SDKManager.getDeviceSDK(sn),
                        new PayloadAuthorityGrabRequest().setPayloadIndex(new PayloadIndex(param.getPayloadIndex())));
                break;
            // 处理无效参数情况
            default:
                return HttpResultResponse.error(CloudSDKErrorEnum.INVALID_PARAMETER);
        }

        ServicesReplyData serviceReply = response.getData();
        return serviceReply.getResult().isSuccess() ?
                HttpResultResponse.success()
                : HttpResultResponse.error(serviceReply.getResult());
    }


    /**
     * 检查是否有负载控制权。
     *
     * @param sn          设备序列号。
     * @param payloadIndex 需要检查权限的负载索引。
     * @return Boolean 表示是否具有权限。true 表示有权限，false 表示无权限。
     * @throws RuntimeException 当设备离线时抛出异常，提示重新启动设备。
     */
    private Boolean checkPayloadAuthority(String sn, String payloadIndex) {
        Optional<DeviceDTO> dockOpt = deviceRedisService.getDeviceOnline(sn);
        // 检查设备是否在线，若离线则抛出异常
        if (dockOpt.isEmpty()) {
            throw new RuntimeException("The dock is offline, please restart the dock.");
        }
        return devicePayloadService.checkAuthorityPayload(dockOpt.get().getChildDeviceSn(), payloadIndex);
    }

    /**
     * 检查无人机起飞条件
     *
     * @param dockSn 机库序列号，用于唯一标识一个机库
     * @throws RuntimeException 如果当前状态不支持起飞，则抛出此异常
     * @throws IllegalArgumentException 如果未能成功获取飞行控制权，则抛出此异常
     */
    private void checkTakeoffCondition(String dockSn) {
        // 获取指定机库序列号的设备在线状态
        Optional<DeviceDTO> dockOpt = deviceRedisService.getDeviceOnline(dockSn);
        // 检查机库是否在线且模式是否为待命状态，否则抛出异常
        if (dockOpt.isEmpty() || DockModeCodeEnum.IDLE != deviceService.getDockMode(dockSn)) {
            throw new RuntimeException("The current state does not support takeoff.");
        }

        // 尝试获取飞行控制权限
        HttpResultResponse result = seizeAuthority(dockSn, DroneAuthorityEnum.FLIGHT, null);
        // 如果获取权限操作失败，抛出异常
        if (HttpResultResponse.CODE_SUCCESS != result.getCode()) {
            throw new IllegalArgumentException(result.getMessage());
        }

    }

    /*@Override
    public HttpResultResponse payloadCommands(PayloadCommandsParam param) throws Exception {
        param.getCmd().getClazz()
                .getDeclaredConstructor(DronePayloadParam.class)
                .newInstance(param.getData())
                .checkCondition(param.getSn());

        TopicServicesResponse<ServicesReplyData> response = abstractControlService.payloadControl(
                SDKManager.getDeviceSDK(param.getSn()), param.getCmd().getCmd(),
                mapper.convertValue(param.getData(), param.getCmd().getCmd().getClazz()));

        ServicesReplyData serviceReply = response.getData();
        return serviceReply.getResult().isSuccess() ?
                HttpResultResponse.success()
                : HttpResultResponse.error(serviceReply.getResult());
    }*/

    private void checkFlyToCondition(String dockSn) {
        // TODO 设备固件版本不兼容情况
        Optional<DeviceDTO> dockOpt = deviceRedisService.getDeviceOnline(dockSn);
        if (dockOpt.isEmpty()) {
            throw new RuntimeException("The dock is offline, please restart the dock.");
        }

        DroneModeCodeEnum deviceMode = deviceService.getDeviceMode(dockOpt.get().getChildDeviceSn());
        if (DroneModeCodeEnum.MANUAL != deviceMode) {
            throw new RuntimeException("The current state of the drone does not support this function, please try again later.");
        }

        HttpResultResponse result = seizeAuthority(dockSn, DroneAuthorityEnum.FLIGHT, null);
        if (HttpResultResponse.CODE_SUCCESS != result.getCode()) {
            throw new IllegalArgumentException(result.getMessage());
        }
    }

}
