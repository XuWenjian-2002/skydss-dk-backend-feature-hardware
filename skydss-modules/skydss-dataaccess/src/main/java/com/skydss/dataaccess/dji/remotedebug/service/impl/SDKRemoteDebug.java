package com.skydss.dataaccess.dji.remotedebug.service.impl;

import com.dji.sdk.cloudapi.debug.RemoteDebugProgress;
import com.dji.sdk.cloudapi.debug.api.AbstractDebugService;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.events.EventsDataRequest;
import com.dji.sdk.mqtt.events.TopicEventsRequest;
import com.dji.sdk.mqtt.events.TopicEventsResponse;
import com.skydss.dataaccess.component.mqtt.model.EventsReceiver;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.enums.UserTypeEnum;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * SDK 远程调试服务实现类，用于处理远程调试相关的请求和响应。
 */
@Service
@Slf4j
public class SDKRemoteDebug extends AbstractDebugService {

    @Autowired
    private IWebSocketMessageService webSocketMessageService;

    @Autowired
    private IDeviceRedisService deviceRedisService;

    /**
     * 处理远程调试进度的请求，并返回相应的响应。
     * 强制关舱盖进度、机场重启进度、飞行器开机进度、飞行器关机进度、飞行器数据格式化进度、机场数据格式化进度、打开舱盖进度、关闭舱盖进度、
     * 推杆展开进度、推杆闭合进度、打开充电进度、关闭充电进度、eSIM 激活进度、eSIM 的运营商切换进
     *
     * @param request 包含远程调试进度相关数据的请求对象，类型为 TopicEventsRequest<EventsDataRequest<RemoteDebugProgress>>。
     * @param headers 消息头信息，类型为 MessageHeaders，用于传递额外的上下文信息。
     * @return 返回一个 TopicEventsResponse<MqttReply> 对象，包含 MQTT 响应数据。
     * @throws RuntimeException 如果设备离线，则抛出运行时异常。
     */
    @Override
    public TopicEventsResponse<MqttReply> remoteDebugProgress(TopicEventsRequest<EventsDataRequest<RemoteDebugProgress>> request, MessageHeaders headers) {
        // 提取设备序列号（SN）
        String sn = request.getGateway();

        // 构建事件接收器对象，设置输出、结果、BID 和 SN
        EventsReceiver<RemoteDebugProgress> eventsReceiver = new EventsReceiver<RemoteDebugProgress>()
                .setOutput(request.getData().getOutput()).setResult(request.getData().getResult());
        eventsReceiver.setBid(request.getBid());
        eventsReceiver.setSn(sn);

        // 记录调试进度日志
        log.info("SN: {}, {} ===> Control progress: {}", sn, request.getMethod(), eventsReceiver.getOutput().getProgress());

        // 如果结果不成功，记录错误日志
        if (!eventsReceiver.getResult().isSuccess()) {
            log.error("SN: {}, {} ===> Error: {}", sn, request.getMethod(), eventsReceiver.getResult());
        }

        // 从 Redis 中获取设备在线状态
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(sn);

        // 如果设备离线，抛出异常
        if (deviceOpt.isEmpty()) {
            throw new RuntimeException("The device is offline.");
        }

        // 获取设备信息并发送 WebSocket 消息
        DeviceDTO device = deviceOpt.get();
        webSocketMessageService.sendBatch(device.getWorkspaceId(), UserTypeEnum.WEB.getVal(),
                request.getMethod(), eventsReceiver);

        // 返回成功的 MQTT 响应
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }

}
