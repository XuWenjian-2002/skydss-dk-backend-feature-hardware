package com.skydss.dataaccess.dji.control.service.impl;

import com.dji.sdk.cloudapi.control.*;
import com.dji.sdk.cloudapi.control.api.AbstractControlService;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.events.TopicEventsRequest;
import com.dji.sdk.mqtt.events.TopicEventsResponse;
import com.skydss.dataaccess.component.websocket.model.BizCodeEnum;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import com.skydss.dataaccess.dji.control.model.dto.ResultNotifyDTO;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.enums.UserTypeEnum;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author sean
 * @version 1.7
 * @date 2023/7/4
 */
@Service
@Slf4j
public class SDKControlService extends AbstractControlService {

    @Autowired
    private IWebSocketMessageService webSocketMessageService;

    @Autowired
    private IDeviceRedisService deviceRedisService;

    /**
     * 处理 flyto 执行结果事件通知
     *
     * @param request 包含飞到指定点进度信息的请求对象
     * @param headers 消息头，包含额外的通信信息
     * @return 返回一个包含MQTT回复信息的TopicEventsResponse对象，表示处理结果
     */
    @Override
    public TopicEventsResponse<MqttReply> flyToPointProgress(TopicEventsRequest<FlyToPointProgress> request, MessageHeaders headers) {
        // 获取机场序列号
        String dockSn  = request.getGateway();

        // 检查机场是否在线
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(dockSn);
        if (deviceOpt.isEmpty()) {
            log.error("The dock is offline.");
            return null;
        }

        // 获取飞行到指定点的进度信息
        FlyToPointProgress eventsReceiver = request.getData();
        // 通过WebSocket发送通知消息给相关用户
        webSocketMessageService.sendBatch(
                deviceOpt.get().getWorkspaceId(),
                UserTypeEnum.WEB.getVal(),
                BizCodeEnum.FLY_TO_POINT_PROGRESS.getCode(),
                ResultNotifyDTO.builder().sn(dockSn)
                        .message(eventsReceiver.getResult().toString())
                        .result(eventsReceiver.getResult().getCode())
                        .build());
        // 构建并返回成功响应对象
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }

    /**
     * 处理一键起飞结果事件通知
     *
     * @param request 包含起飞到指定点进度信息的请求对象
     * @param headers 消息头，包含额外的通信信息
     * @return 返回一个包含成功回复的响应对象，如果基站不在线则返回null
     */
    @Override
    public TopicEventsResponse<MqttReply> takeoffToPointProgress(TopicEventsRequest<TakeoffToPointProgress> request, MessageHeaders headers) {
        // 获取请求中的机场序列号
        String dockSn  = request.getGateway();

        // 检查机场是否在线
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(dockSn);
        if (deviceOpt.isEmpty()) {
            log.error("The dock is offline.");
            return null;
        }

        // 获取请求中的起飞到指定点进度数据
        TakeoffToPointProgress eventsReceiver = request.getData();

        // 通过WebSocket发送通知消息给用户
        webSocketMessageService.sendBatch(deviceOpt.get().getWorkspaceId(), UserTypeEnum.WEB.getVal(),
                BizCodeEnum.TAKE_OFF_TO_POINT_PROGRESS.getCode(),
                ResultNotifyDTO.builder().sn(dockSn)
                        .message(eventsReceiver.getResult().toString())
                        .result(eventsReceiver.getResult().getCode())
                        .build());

        // 构建并返回一个包含成功回复的响应对象
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }

    /**
     * 处理 DRC链路状态通知的业务方法
     * 当DRM状态发生变化时，通过MQTT协议发送通知
     *
     * @param request 包含DRM状态通知信息的请求对象
     * @param headers 消息头，包含额外的通信信息
     * @return 返回MQTT回复的消息对象，表示处理结果
     */
    @Override
    public TopicEventsResponse<MqttReply> drcStatusNotify(TopicEventsRequest<DrcStatusNotify> request, MessageHeaders headers) {
        // 获取请求中的机场序列号
        String dockSn  = request.getGateway();

        // 检查机场设备在线状态
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(dockSn);
        // 如果设备不在线，则返回null表示处理失败
        if (deviceOpt.isEmpty()) {
            return null;
        }

        // 获取DRC状态通知的具体信息
        DrcStatusNotify eventsReceiver = request.getData();
        // 如果DRM状态通知结果不成功，则通过WebSocket发送批量通知
        if (DrcStatusErrorEnum.SUCCESS != eventsReceiver.getResult()) {
            webSocketMessageService.sendBatch(
                    deviceOpt.get().getWorkspaceId(), UserTypeEnum.WEB.getVal(), BizCodeEnum.DRC_STATUS_NOTIFY.getCode(),
                    ResultNotifyDTO.builder().sn(dockSn)
                            .message(eventsReceiver.getResult().getMessage())
                            .result(eventsReceiver.getResult().getCode()).build());
        }
        // 无论通知结果如何，都返回MQTT回复消息表示处理完成
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }

    /**
     * 处理DRC-飞行控制无效原因通知
     * @param request  data
     * @param headers   The headers for a {@link Message}.
     * @return events_reply
     */
    @Override
    public TopicEventsResponse<MqttReply> joystickInvalidNotify(TopicEventsRequest<JoystickInvalidNotify> request, MessageHeaders headers) {
        // 获取请求中的机场序列号
        String dockSn  = request.getGateway();

        // 检查机场设备在线状态
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(dockSn);
        // 如果设备不在线，则返回null表示处理失败
        if (deviceOpt.isEmpty()) {
            return null;
        }

        JoystickInvalidNotify eventsReceiver = request.getData();
        webSocketMessageService.sendBatch(
                deviceOpt.get().getWorkspaceId(), UserTypeEnum.WEB.getVal(), BizCodeEnum.JOYSTICK_INVALID_NOTIFY.getCode(),
                ResultNotifyDTO.builder().sn(dockSn)
                        .message(eventsReceiver.getReason().getMessage())
                        .result(eventsReceiver.getReason().getVal()).build());
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }
}
