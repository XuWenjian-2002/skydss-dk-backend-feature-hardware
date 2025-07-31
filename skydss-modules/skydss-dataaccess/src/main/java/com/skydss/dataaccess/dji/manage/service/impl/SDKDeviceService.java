package com.skydss.dataaccess.dji.manage.service.impl;

import com.dji.sdk.cloudapi.device.*;
import com.dji.sdk.cloudapi.device.api.AbstractDeviceService;
import com.dji.sdk.cloudapi.tsa.DeviceIconUrl;
import com.dji.sdk.cloudapi.tsa.IconUrlEnum;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.config.version.GatewayManager;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.osd.TopicOsdRequest;
import com.dji.sdk.mqtt.state.TopicStateRequest;
import com.dji.sdk.mqtt.status.TopicStatusRequest;
import com.dji.sdk.mqtt.status.TopicStatusResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccess.component.websocket.WebSocket;
import com.skydss.dataaccess.component.websocket.model.BizCodeEnum;
import com.skydss.dataaccess.component.websocket.model.WebSocketMessage;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.dto.DevicePayloadReceiver;
import com.skydss.dataaccess.dji.manage.model.enums.DeviceFirmwareStatusEnum;
import com.skydss.dataaccess.dji.manage.model.param.DeviceQueryParam;
import com.skydss.dataaccess.dji.manage.model.vo.AircraftVo;
import com.skydss.dataaccess.dji.manage.service.IDeviceDictionaryService;
import com.skydss.dataaccess.dji.manage.service.IDevicePayloadService;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import com.skydss.dataaccess.dji.manage.service.IDeviceService;
import com.skydss.common.adapter.DataAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author sean
 * @version 1.7
 * @date 2023/7/4
 */
@Service
@Slf4j
public class SDKDeviceService extends AbstractDeviceService {

    @Autowired
    private IDeviceRedisService deviceRedisService;

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private IDeviceDictionaryService dictionaryService;

    @Autowired
    private IWebSocketMessageService webSocketMessageService;

    @Autowired
    private IDevicePayloadService devicePayloadService;

    @Autowired
    private WebSocket webSocket;

    @Autowired
    private ObjectMapper mapper;

    /*@Autowired
    private DataAdapter dataAdapter;*/

    /**
     * 设备拓扑更新 Gateway device + sub device online
     * 适用于 DJI RC Pro 行业版、DJI RC Plus 2 行业版、DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * 此方法处理设备上线请求，验证网关和子设备的在线状态，并更新它们的拓扑关系
     * 如果设备已经在线，只需更新在线状态如果设备不在线，会更新其父设备信息，并执行上线操作
     *
     * @param request 包含更新拓扑结构请求的数据
     * @param headers 消息头，包含额外的通信信息
     * @return 返回设备上线的响应结果，包括是否成功
     */
    @Override
    public TopicStatusResponse<MqttReply> updateTopoOnline(TopicStatusRequest<UpdateTopo> request, MessageHeaders headers) {
        // 获取子设备的序列号
        UpdateTopoSubDevice updateTopoSubDevice = request.getData().getSubDevices().get(0);
        String deviceSn = updateTopoSubDevice.getSn();

        // 从Redis中获取设备和网关的在线状态
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(deviceSn);
        Optional<DeviceDTO> gatewayOpt = deviceRedisService.getDeviceOnline(request.getFrom());

        // 注册设备和网关到SDK管理器
        GatewayManager gatewayManager = SDKManager.registerDevice(
                request.getFrom(),
                deviceSn,
                request.getData().getDomain(),
                request.getData().getType(),
                request.getData().getSubType(),
                request.getData().getThingVersion(),
                updateTopoSubDevice.getThingVersion()
        );

        // 如果设备和网关都在线，更新设备在线状态并返回成功响应
        if (deviceOpt.isPresent() && gatewayOpt.isPresent()) {
            deviceOnlineAgain(deviceOpt.get().getWorkspaceId(), request.getFrom(), deviceSn);
            return new TopicStatusResponse<MqttReply>().setData(MqttReply.success());
        }

        // 更新子设备的父设备信息
        changeSubDeviceParent(deviceSn, request.getFrom());

        // 将网关信息转换为DeviceDTO对象
        DeviceDTO gateway = deviceGatewayConvertToDevice(request.getFrom(), request.getData());

        // 主要作用是保存或更新设备信息，并将其标记为在线状态
        Optional<DeviceDTO> gatewayEntityOpt = onlineSaveDevice(gateway, deviceSn, null);
        if (gatewayEntityOpt.isEmpty()) {
            log.error("Failed to go online, please check the status data or code logic.");
            return null;
        }

        // 将子设备信息转换为DeviceDTO对象
        DeviceDTO subDevice = subDeviceConvertToDevice(updateTopoSubDevice);

        // 保存或更新子设备信息，并将其标记为在线状态
        Optional<DeviceDTO> subDeviceEntityOpt = onlineSaveDevice(subDevice, null, gateway.getDeviceSn());
        if (subDeviceEntityOpt.isEmpty()) {
            log.error("Failed to go online, please check the status data or code logic.");
            return null;
        }

        // 获取更新后的子设备和网关对象
        subDevice = subDeviceEntityOpt.get();
        gateway = gatewayEntityOpt.get();

        // 执行子设备和网关的上线操作
        dockGoOnline(gateway, subDevice);
        deviceService.gatewayOnlineSubscribeTopic(gatewayManager);

        // 如果子设备未关联到任何工作空间，直接返回成功响应
        if (!StringUtils.hasText(subDevice.getWorkspaceId())) {
            return new TopicStatusResponse<MqttReply>().setData(MqttReply.success());
        }

        // 订阅与子设备上线相关的主题，并推送上线拓扑信息
        deviceService.subDeviceOnlineSubscribeTopic(gatewayManager);
        deviceService.pushDeviceOnlineTopo(gateway.getWorkspaceId(), gateway.getDeviceSn(), subDevice.getDeviceSn());

        /*String jsonStr = """
                {
                    "activation_time": 1706039834,
                    "attitude_head": 35.2,
                    "attitude_pitch": -2.1,
                    "attitude_roll": 1.8,
                    "latitude": 32.123456,
                    "longitude": 120.654321,
                    "height": 150.5,
                    "battery": {
                        "batteries": [{"sn": "6Q7PLAXDA0019B"}]
                    }
                }
                """;
        String templateName = "tdengine-mapping"; // 对应templates/tdengine-mapping.xml

        try {
            dataAdapter.process(jsonStr, templateName);
        } catch (Exception e) {
            log.error("Failed to process data: {}", e.getMessage());
            throw new RuntimeException(e);
        }*/

        // 记录子设备上线日志
        log.debug("{} online.", subDevice.getDeviceSn());

        // 返回设备上线成功响应
        return new TopicStatusResponse<MqttReply>().setData(MqttReply.success());
    }

    /**
     * 设备拓扑更新 Sub device offline
     * 适用于 DJI RC Pro 行业版、DJI RC Plus 2 行业版、DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * 此方法处理设备下线请求，验证网关和子设备的在线状态，并更新它们的拓扑关系
     * 如果设备不在线，会更新其父设备信息，并执行下线操作
     *
     * @param request 包含更新拓扑结构请求的数据
     */
    @Override
    public TopicStatusResponse<MqttReply> updateTopoOffline(TopicStatusRequest<UpdateTopo> request, MessageHeaders headers) {
        // 注册或获取网关设备信息
        GatewayManager gatewayManager = SDKManager.registerDevice(request.getFrom(), null,
                request.getData().getDomain(), request.getData().getType(),
                request.getData().getSubType(), request.getData().getThingVersion(), null);
        // 订阅网关设备在线状态主题
        deviceService.gatewayOnlineSubscribeTopic(gatewayManager);
        // 只有遥控器登录，飞机没有连接。
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(request.getFrom());
        if (deviceOpt.isEmpty()) {
            // 第一次连接时
            DeviceDTO gatewayDevice = deviceGatewayConvertToDevice(request.getFrom(), request.getData());
            Optional<DeviceDTO> gatewayDeviceOpt = onlineSaveDevice(gatewayDevice, null, null);
            if (gatewayDeviceOpt.isEmpty()) {
                return null;
            }
            // 推送设备在线拓扑结构更新
            deviceService.pushDeviceOnlineTopo(gatewayDeviceOpt.get().getWorkspaceId(), request.getFrom(), null);
            // 返回成功响应
            return new TopicStatusResponse<MqttReply>().setData(MqttReply.success());
        }

        String deviceSn = deviceOpt.get().getChildDeviceSn();
        // 如果没有关联子设备SN，则直接返回成功
        if (!StringUtils.hasText(deviceSn)) {
            return new TopicStatusResponse<MqttReply>().setData(MqttReply.success());
        }

        // 处理子设备下线
        deviceService.subDeviceOffline(deviceSn);
        // 返回成功响应
        return new TopicStatusResponse<MqttReply>().setData(MqttReply.success());
    }

    /**
     * 处理机场OSD
     * 此方法负责根据请求更新并推送设备的OSD信息
     *
     * @param request
     * @param headers
     */
    @Override
    public void osdDock(TopicOsdRequest<OsdDock> request, MessageHeaders headers) {
        // 获取请求来源设备的序列号
        String from = request.getFrom();
        // 尝试从在线设备中获取设备信息
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(from);
        // 如果设备不在线或未绑定工作空间，则尝试从数据库中获取设备信息
        if (deviceOpt.isEmpty() || !StringUtils.hasText(deviceOpt.get().getWorkspaceId())) {
            deviceOpt = deviceService.getDeviceBySn(from);
            // 如果设备不存在，则记录错误并返回
            if (deviceOpt.isEmpty()) {
                log.error("Please restart the drone.");
                return;
            }
        }

        // 获取设备信息
        DeviceDTO device = deviceOpt.get();
        // 如果设备未绑定工作空间，则记录错误
        if (!StringUtils.hasText(device.getWorkspaceId())) {
            log.error("Please bind the dock first.");
        }
        // 如果设备有关联的子设备，则获取并设置子设备信息
        if (StringUtils.hasText(device.getChildDeviceSn())) {
            deviceService.getDeviceBySn(device.getChildDeviceSn()).ifPresent(device::setChildren);
        }

        // 更新设备在线状态
        deviceRedisService.setDeviceOnline(device);
        // 填充机场OSD
        fillDockOsd(from, request.getData());

        // 推送OSD信息到Web端
        deviceService.pushOsdDataToWeb(device.getWorkspaceId(), BizCodeEnum.DOCK_OSD, from, request.getData());
    }

    /**
     * 处理连接机场的无人机的OSD请求的方法
     * 该方法用于更新接机场的无人机的在线状态和OSD数据，并将其推送到Web端
     *
     * @param request 包含OSD数据的请求对象
     * @param headers 消息头，包含额外的通信信息
     */
    @Override
    public void osdDockDrone(TopicOsdRequest<OsdDockDrone> request, MessageHeaders headers) {
        // 获取请求来源设备的序列号
        String from = request.getFrom();

        // 尝试从Redis中获取在线设备信息
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(from);
        if (deviceOpt.isEmpty()) {
            // 如果Redis中没有该设备信息，尝试从数据库中获取
            deviceOpt = deviceService.getDeviceBySn(from);
            if (deviceOpt.isEmpty()) {
                // 如果设备不存在，记录错误日志并返回
                log.error("Please restart the drone.");
                return;
            }
        }

        // 检查设备的工作空间ID是否为空
        if (!StringUtils.hasText(deviceOpt.get().getWorkspaceId())) {
            // 如果工作空间ID为空，记录错误日志
            log.error("Please restart the drone.");
        }

        // 获取设备信息
        DeviceDTO device = deviceOpt.get();
        // 更新Redis中的设备在线状态
        deviceRedisService.setDeviceOnline(device);
        // 更新Redis中的设备OSD数据
        deviceRedisService.setDeviceOsd(from, request.getData());
        OsdDockDrone data = request.getData();
        AircraftVo aircraft = new AircraftVo();
        aircraft.setSn(device.getDeviceSn());
        aircraft.setParentSn(device.getParentSn());
        aircraft.setLongitude(data.getLongitude());
        aircraft.setLatitude(data.getLatitude());
        aircraft.setHeight(data.getHeight());
        DroneModeCodeEnum modeCode = data.getModeCode();
        aircraft.setModeCode(modeCode.name());

        WebSocketMessage webSocketMessage = new WebSocketMessage(device.getDeviceSn(), aircraft);

        try {
            webSocket.sendMessage(mapper.writeValueAsString(webSocketMessage));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        // 将OSD数据推送到Web端
        //deviceService.pushOsdDataToWeb(device.getWorkspaceId(), BizCodeEnum.DEVICE_OSD, from, request.getData());
    }

    /**
     * 处理遥控器的OSD请求的方法
     *
     * @param request 包含遥控器OSD请求的详细信息，包括发送方、数据内容等
     * @param headers 消息头信息，通常用于传递额外的元数据
     */
    @Override
    public void osdRemoteControl(TopicOsdRequest<OsdRemoteControl> request, MessageHeaders headers) {
        // 获取请求的发送方标识
        String from = request.getFrom();

        // 尝试从Redis中获取在线设备信息
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(from);
        if (deviceOpt.isEmpty()) {
            // 如果Redis中没有该设备的在线信息，则尝试从数据库中获取设备信息
            deviceOpt = deviceService.getDeviceBySn(from);
            if (deviceOpt.isEmpty()) {
                // 如果设备信息在数据库中也不存在，则记录错误日志并返回
                log.error("Please restart the drone.");
                return;
            }
        }

        // 获取设备信息对象
        DeviceDTO device = deviceOpt.get();

        // 如果设备有关联的子设备序列号，则获取并设置子设备信息
        if (StringUtils.hasText(device.getChildDeviceSn())) {
            deviceService.getDeviceBySn(device.getChildDeviceSn()).ifPresent(device::setChildren);
        }

        // 更新Redis中的设备在线状态
        deviceRedisService.setDeviceOnline(device);

        // 解析请求中的OSD数据
        OsdRemoteControl data = request.getData();

        // 将OSD数据中的地理位置和高度信息推送到Pilot
        deviceService.pushOsdDataToPilot(device.getWorkspaceId(), from,
                new DeviceOsdHost()
                        .setLatitude(data.getLatitude())
                        .setLongitude(data.getLongitude())
                        .setHeight(data.getHeight()));

        // 将OSD数据推送到Web客户端，使用业务代码标识为远程控制OSD数据
        deviceService.pushOsdDataToWeb(device.getWorkspaceId(), BizCodeEnum.RC_OSD, from, data);
    }

    /**
     * 处理连接遥控器的无人机OSD数据请求
     *
     * @param request 包含OSD数据请求的封装对象，包括发送方信息和OSD数据
     * @param headers 消息头，包含额外的请求头信息，未在本方法中使用
     */
    @Override
    public void osdRcDrone(TopicOsdRequest<OsdRcDrone> request, MessageHeaders headers) {
        // 获取请求发送方标识
        String from = request.getFrom();
        // 尝试从Redis中获取在线设备信息
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(from);
        if (deviceOpt.isEmpty()) {
            // 如果设备不在线，尝试从数据库中获取设备信息
            deviceOpt = deviceService.getDeviceBySn(from);
            if (deviceOpt.isEmpty()) {
                // 如果无法找到设备，记录错误日志并返回
                log.error("Please restart the drone.");
                return;
            }
        }
        // 获取设备信息
        DeviceDTO device = deviceOpt.get();
        // 检查设备是否已绑定工作空间
        if (!StringUtils.hasText(device.getWorkspaceId())) {
            log.error("Please bind the drone first.");
        }

        // 更新设备在线状态
        deviceRedisService.setDeviceOnline(device);

        // 获取OSD数据
        OsdRcDrone data = request.getData();
        // 将OSD数据推送至飞行员客户端
        deviceService.pushOsdDataToPilot(device.getWorkspaceId(), from,
                new DeviceOsdHost()
                        .setLatitude(data.getLatitude())
                        .setLongitude(data.getLongitude())
                        .setElevation(data.getElevation())
                        .setHeight(data.getHeight())
                        .setAttitudeHead(data.getAttitudeHead())
                        .setElevation(data.getElevation())
                        .setHorizontalSpeed(data.getHorizontalSpeed())
                        .setVerticalSpeed(data.getVerticalSpeed()));
        // 将OSD数据推送至Web客户端
        deviceService.pushOsdDataToWeb(device.getWorkspaceId(), BizCodeEnum.DEVICE_OSD, from, data);
    }

    /**
     * 机场的固件版本更新.
     *
     * @param request 包含固件版本更新信息的请求对象.
     * @param headers 消息头信息，未在此方法中使用.
     */
    @Override
    public void dockFirmwareVersionUpdate(TopicStateRequest<DockFirmwareVersion> request, MessageHeaders headers) {
        // 如果报告的版本为空，将不进行处理，以防止误导页面。
        if (!StringUtils.hasText(request.getData().getFirmwareVersion())) {
            return;
        }

        // 构建DeviceDTO对象，用于更新设备的固件版本和状态.
        DeviceDTO device = DeviceDTO.builder()
                .deviceSn(request.getFrom())
                .firmwareVersion(request.getData().getFirmwareVersion())
                .firmwareStatus(request.getData().getNeedCompatibleStatus() ?
                        DeviceFirmwareStatusEnum.UNKNOWN : DeviceFirmwareStatusEnum.CONSISTENT_UPGRADE)
                .build();

        // 调用服务层方法更新设备信息，并检查更新是否成功.
        boolean isUpd = deviceService.updateDevice(device);
        // 如果更新失败，记录错误日志.
        if (!isUpd) {
            log.error("Data update of firmware version failed. SN: {}", request.getFrom());
        }
    }

    /**
     * 遥控器和无人机的固件版本更新 Pilot上云
     *
     * @param request 包含固件版本更新请求的封装对象，包括发送方信息和固件版本数据
     * @param headers 消息头，包含额外的请求头信息，未在本方法中使用
     */
    @Override
    public void rcAndDroneFirmwareVersionUpdate(TopicStateRequest<FirmwareVersion> request, MessageHeaders headers) {
        // 如果报告的版本为空，将不进行处理，以防止误导页面。
        if (!StringUtils.hasText(request.getData().getFirmwareVersion())) {
            return;
        }

        // 构建DeviceDTO对象，用于更新设备的固件版本信息.
        DeviceDTO device = DeviceDTO.builder()
                .deviceSn(request.getFrom())
                .firmwareVersion(request.getData().getFirmwareVersion())
                .build();

        // 尝试更新设备的固件版本信息，并记录更新结果.
        boolean isUpd = deviceService.updateDevice(device);
        if (!isUpd) {
            // 如果更新失败，记录错误日志.
            log.error("Data update of firmware version failed. SN: {}", request.getFrom());
        }
    }

    /**
     * 负载固件版本更新 Pilot上云
     *
     * @param request 包含载荷固件版本信息的请求对象。
     * @param headers 消息头信息，未在方法中使用。
     */
    @Override
    public void rcPayloadFirmwareVersionUpdate(TopicStateRequest<PayloadFirmwareVersion> request, MessageHeaders headers) {
        // 如果报告的版本为空，将不进行处理，以防止误导页面。
        if (!StringUtils.hasText(request.getData().getFirmwareVersion())) {
            return;
        }

        // 调用服务方法更新载荷的固件版本信息，并检查更新是否成功。
        boolean isUpd = devicePayloadService.updateFirmwareVersion(request.getFrom(), request.getData());
        // 如果更新失败，记录错误日志。
        if (!isUpd) {
            log.error("Data update of payload firmware version failed. SN: {}", request.getFrom());
        }
    }

    /**
     * 飞行控制权更新
     * 当接收到基站控制源更新请求时，此方法将处理并更新控制源信息。
     *
     * @param request 包含基站控制源信息的请求对象。
     * @param headers 消息头信息，未在方法中使用。
     */
    @Override
    public void dockControlSourceUpdate(TopicStateRequest<DockDroneControlSource> request, MessageHeaders headers) {
        // 如果控件源为空，则不会处理它。
        if (ControlSourceEnum.UNKNOWN == request.getData().getControlSource()) {
            return;
        }
        // 获取当前设备的在线状态，如果设备不在线，则不处理。
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(request.getFrom());
        if (deviceOpt.isEmpty()) {
            return;
        }
        // 获取机场的在线状态，如果基站不在线，则不处理。
        Optional<DeviceDTO> dockOpt = deviceRedisService.getDeviceOnline(request.getGateway());
        if (dockOpt.isEmpty()) {
            return;
        }

        // 更新机场的飞行控制信息。
        deviceService.updateFlightControl(dockOpt.get(), request.getData().getControlSource());
        // 更新负载的控制信息。
        devicePayloadService.updatePayloadControl(deviceOpt.get(),
                request.getData().getPayloads().stream()
                        .map(p -> DevicePayloadReceiver.builder()
                                .controlSource(p.getControlSource())
                                .payloadIndex(p.getPayloadIndex())
                                .sn(p.getSn())
                                .deviceSn(request.getFrom())
                                .build()).collect(Collectors.toList()));
    }

    /**
     * 无人机控制源更新 Pilot上云
     *
     * @param request 包含遥控器控制源信息的请求对象。
     * @param headers 消息头信息，未在方法中使用。
     */
    @Override
    public void rcControlSourceUpdate(TopicStateRequest<RcDroneControlSource> request, MessageHeaders headers) {
        // 如果控件源为空，则不会处理它。
        if (ControlSourceEnum.UNKNOWN == request.getData().getControlSource()) {
            return;
        }
        // 获取当前设备的在线状态，如果设备不在线，则不处理。
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(request.getFrom());
        if (deviceOpt.isEmpty()) {
            return;
        }
        // 获取遥控器的在线状态，如果遥控器不在线，则不处理。
        Optional<DeviceDTO> dockOpt = deviceRedisService.getDeviceOnline(request.getGateway());
        if (dockOpt.isEmpty()) {
            return;
        }

        // 更新遥控器的飞行控制信息。
        deviceService.updateFlightControl(dockOpt.get(), request.getData().getControlSource());
        // 更新负载的控制信息。
        devicePayloadService.updatePayloadControl(deviceOpt.get(),
                request.getData().getPayloads().stream()
                        .map(p -> DevicePayloadReceiver.builder()
                                .controlSource(p.getControlSource())
                                .payloadIndex(p.getPayloadIndex())
                                .sn(p.getSn())
                                .deviceSn(request.getFrom())
                                .build()).collect(Collectors.toList()));
    }

    private void dockGoOnline(DeviceDTO gateway, DeviceDTO subDevice) {
        if (DeviceDomainEnum.DOCK != gateway.getDomain()) {
            return;
        }
        if (!StringUtils.hasText(gateway.getWorkspaceId())) {
            log.error("The dock is not bound, please bind it first and then go online.");
            return;
        }
        if (!Objects.requireNonNullElse(subDevice.getBoundStatus(), false)) {
            // Directly bind the drone of the dock to the same workspace as the dock.
            deviceService.bindDevice(DeviceDTO.builder().deviceSn(subDevice.getDeviceSn()).workspaceId(gateway.getWorkspaceId()).build());
            subDevice.setWorkspaceId(gateway.getWorkspaceId());
        }
        deviceRedisService.setDeviceOnline(subDevice);
    }

    private void changeSubDeviceParent(String deviceSn, String gatewaySn) {
        List<DeviceDTO> gatewaysList = deviceService.getDevicesByParams(
                DeviceQueryParam.builder()
                        .childSn(deviceSn)
                        .build());
        gatewaysList.stream()
                .filter(gateway -> !gateway.getDeviceSn().equals(gatewaySn))
                .forEach(gateway -> {
                    gateway.setChildDeviceSn("");
                    deviceService.updateDevice(gateway);
                    deviceRedisService.getDeviceOnline(gateway.getDeviceSn())
                            .ifPresent(device -> {
                                device.setChildDeviceSn(null);
                                deviceRedisService.setDeviceOnline(device);
                            });
                });
    }


    public void deviceOnlineAgain(String workspaceId, String gatewaySn, String deviceSn) {
        DeviceDTO device = DeviceDTO.builder().loginTime(LocalDateTime.now()).deviceSn(deviceSn).build();
        DeviceDTO gateway = DeviceDTO.builder()
                .loginTime(LocalDateTime.now())
                .deviceSn(gatewaySn)
                .childDeviceSn(deviceSn).build();
        deviceService.updateDevice(gateway);
        deviceService.updateDevice(device);
        gateway = deviceRedisService.getDeviceOnline(gatewaySn).map(g -> {
            g.setChildDeviceSn(deviceSn);
            return g;
        }).get();
        device = deviceRedisService.getDeviceOnline(deviceSn).map(d -> {
            d.setParentSn(gatewaySn);
            return d;
        }).get();
        deviceRedisService.setDeviceOnline(gateway);
        deviceRedisService.setDeviceOnline(device);
        if (StringUtils.hasText(workspaceId)) {
            deviceService.subDeviceOnlineSubscribeTopic(SDKManager.getDeviceSDK(gatewaySn));
        }

        log.warn("{} is already online.", deviceSn);
    }

    /**
     * Convert the received gateway device object into a database entity object.
     * @param gateway
     * @return
     */
    private DeviceDTO deviceGatewayConvertToDevice(String gatewaySn, UpdateTopo gateway) {
        if (null == gateway) {
            throw new IllegalArgumentException();
        }
        return DeviceDTO.builder()
                .deviceSn(gatewaySn)
                .subType(gateway.getSubType())
                .type(gateway.getType())
                .thingVersion(gateway.getThingVersion())
                .domain(gateway.getDomain())
                .controlSource(gateway.getSubDevices().isEmpty() ? null :
                        ControlSourceEnum.find(gateway.getSubDevices().get(0).getIndex().getControlSource()))
                .build();
    }

    /**
     * Convert the received drone device object into a database entity object.
     * @param device
     * @return
     */
    private DeviceDTO subDeviceConvertToDevice(UpdateTopoSubDevice device) {
        if (null == device) {
            throw new IllegalArgumentException();
        }
        return DeviceDTO.builder()
                .deviceSn(device.getSn())
                .type(device.getType())
                .subType(device.getSubType())
                .thingVersion(device.getThingVersion())
                .domain(device.getDomain())
                //解决manage_device表 device_index没有值的问题
                .controlSource(device.getIndex())
                .build();
    }

    private Optional<DeviceDTO> onlineSaveDevice(DeviceDTO device, String childSn, String parentSn) {

        device.setChildDeviceSn(childSn);
        device.setLoginTime(LocalDateTime.now());

        Optional<DeviceDTO> deviceOpt = deviceService.getDeviceBySn(device.getDeviceSn());

        if (deviceOpt.isEmpty()) {
            device.setIconUrl(new DeviceIconUrl());
            // Set the icon of the gateway device displayed in the pilot's map, required in the TSA module.
            device.getIconUrl().setNormalIconUrl(IconUrlEnum.NORMAL_PERSON.getUrl());
            // Set the icon of the gateway device displayed in the pilot's map when it is selected, required in the TSA module.
            device.getIconUrl().setSelectIconUrl(IconUrlEnum.SELECT_PERSON.getUrl());
            device.setBoundStatus(false);

            // Query the model information of this gateway device.
            dictionaryService.getOneDictionaryInfoByTypeSubType(
                    device.getDomain().getDomain(), device.getType().getType(), device.getSubType().getSubType())
                    .ifPresent(entity -> {
                        device.setDeviceName(entity.getDeviceName());
                        device.setNickname(entity.getDeviceName());
                        device.setDeviceDesc(entity.getDeviceDesc());
                    });
        }
        boolean success = deviceService.saveOrUpdateDevice(device);
        if (!success) {
            return Optional.empty();
        }

        deviceOpt = deviceService.getDeviceBySn(device.getDeviceSn());
        DeviceDTO redisDevice = deviceOpt.get();
        redisDevice.setStatus(true);
        redisDevice.setParentSn(parentSn);

        //使用redisService将设备信息存储到Redis中，并设置过期时间。
        deviceRedisService.setDeviceOnline(redisDevice);
        return deviceOpt;
    }

    /**
     * 填充Dock的OSD信息
     * 此方法用于更新或设置Dock设备的OSD信息，根据不同的条件进行相应的处理
     *
     * @param dockSn Dock设备的序列号，用于标识特定的Dock设备
     * @param dock 要更新或设置的OSD信息对象
     */
    private void fillDockOsd(String dockSn, OsdDock dock) {
        // 尝试从Redis中获取当前Dock设备的OSD信息
        Optional<OsdDock> oldDockOpt = deviceRedisService.getDeviceOsd(dockSn, OsdDock.class);

        // 如果当前Dock的作业编号不为空，则直接返回，无需更新OSD信息
        if (Objects.nonNull(dock.getJobNumber())) {
            return;
        }

        // 如果Redis中不存在当前Dock设备的OSD信息，则直接将新的OSD信息存入Redis
        if (oldDockOpt.isEmpty()) {
            deviceRedisService.setDeviceOsd(dockSn, dock);
            return;
        }

        // 获取Redis中的旧OSD信息
        OsdDock oldDock = oldDockOpt.get();

        // 如果新的OSD信息中的模式代码不为空，则更新新的OSD信息中的DRC状态，并存入Redis
        if (Objects.nonNull(dock.getModeCode())) {
            dock.setDrcState(oldDock.getDrcState());
            deviceRedisService.setDeviceOsd(dockSn, dock);
            return;
        }

        // 如果新的OSD信息中的DRC状态不为空，则更新旧OSD信息中的DRC状态，并存入Redis
        if (Objects.nonNull(dock.getDrcState()) ) {
            oldDock.setDrcState(dock.getDrcState());
            deviceRedisService.setDeviceOsd(dockSn, oldDock);
        }
    }
}
