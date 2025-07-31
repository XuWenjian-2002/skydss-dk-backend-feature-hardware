package com.skydss.dataaccess.dji.manage.service.impl;

import com.dji.sdk.cloudapi.device.DeviceDomainEnum;
import com.dji.sdk.cloudapi.device.DeviceEnum;
import com.dji.sdk.cloudapi.organization.*;
import com.dji.sdk.cloudapi.organization.api.AbstractOrganizationService;
import com.dji.sdk.cloudapi.tsa.DeviceIconUrl;
import com.dji.sdk.cloudapi.tsa.IconUrlEnum;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.requests.TopicRequestsRequest;
import com.dji.sdk.mqtt.requests.TopicRequestsResponse;
import com.skydss.dataaccess.common.error.CommonErrorEnum;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDictionaryDTO;
import com.skydss.dataaccess.dji.manage.model.dto.WorkspaceDTO;
import com.skydss.dataaccess.dji.manage.service.IDeviceDictionaryService;
import com.skydss.dataaccess.dji.manage.service.IDeviceService;
import com.skydss.dataaccess.dji.manage.service.IWorkspaceService;
import com.skydss.system.api.RemoteManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SDK组织管理实现类。处理接收到的组织管理相关消息
 * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
 *
 * @version 1.7
 */
@Service
public class SDKOrganizationService extends AbstractOrganizationService {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private IDeviceDictionaryService dictionaryService;

    @Autowired
    private IWorkspaceService workspaceService;

    @Autowired
    private RemoteManageService remoteManageService;

    /**
     * 处理设备获取设备绑定信息的请求。
     *
     * @param request 请求对象，包含机场绑定状态请求的数据
     * @param headers 消息头信息
     * @return 包含机场绑定状态响应的TopicRequestsResponse对象
     */
    @Override
    public TopicRequestsResponse<MqttReply<AirportBindStatusResponse>> airportBindStatus(TopicRequestsRequest<AirportBindStatusRequest> request, MessageHeaders headers) {
        // 获取请求中的设备列表
        List<BindStatusResponseDevice> data = request.getData().getDevices();

        // 创建一个用于存储绑定状态结果的列表
        List<BindStatusRequestDevice> bindStatusResult = new ArrayList<>();
        // 遍历设备列表，根据设备序列号查询设备信息并处理
        for (BindStatusResponseDevice bindStatus : data) {
            Optional<DeviceDTO> deviceOpt = deviceService.getDeviceBySn(bindStatus.getSn());

            // 如果找到设备信息，则将其转换为绑定状态响应对象；否则，创建一个未绑定的响应对象
            bindStatusResult.add(deviceOpt.isPresent() ? dto2BindStatus(deviceOpt.get()) :
                    new BindStatusRequestDevice().setSn(bindStatus.getSn()).setDeviceBindOrganization(false)

                            //尝试解决报错Error Code: 210002, Error Msg: Invalid parameter.. bindStatus[1].organizationName不能为null
                            .setOrganizationName("")
                            .setOrganizationId("")
                            .setDeviceCallsign(""));
        }

        // 将所有设备的绑定状态封装到响应对象中并返回
        return new TopicRequestsResponse<MqttReply<AirportBindStatusResponse>>()
                .setData(MqttReply.success(new AirportBindStatusResponse().setBindStatus(bindStatusResult)));
    }

    /**
     * 处理设备查询设备绑定对应的组织信息的请求。
     *
     * @param request 包含请求数据的对象，类型为 TopicRequestsRequest<AirportOrganizationGetRequest>。
     *                其中 AirportOrganizationGetRequest 包含设备绑定码等信息。
     * @param headers 消息头信息，类型为 MessageHeaders，用于传递额外的上下文信息。
     * @return 返回一个 TopicRequestsResponse 对象，其中包含 MqttReply 类型的响应数据。
     *         如果成功，MqttReply 中包含 AirportOrganizationGetResponse，包含组织名称；
     *         如果失败，MqttReply 中包含错误信息。
     */
    @Override
    public TopicRequestsResponse<MqttReply<AirportOrganizationGetResponse>> airportOrganizationGet(TopicRequestsRequest<AirportOrganizationGetRequest> request, MessageHeaders headers) {
        // 从请求中提取设备绑定码并进行校验
        AirportOrganizationGetRequest organizationGet = request.getData();
        if (!StringUtils.hasText(organizationGet.getDeviceBindingCode())) {
            return new TopicRequestsResponse().setData(MqttReply.error(CommonErrorEnum.ILLEGAL_ARGUMENT));
        }

        // 根据设备绑定码查询工作空间信息
        Optional<WorkspaceDTO> workspace = workspaceService.getWorkspaceNameByBindCode(organizationGet.getDeviceBindingCode());
        if (workspace.isEmpty()) {
            return new TopicRequestsResponse().setData(MqttReply.error(CommonErrorEnum.GET_ORGANIZATION_FAILED));
        }

        // 构造成功的响应，包含查询到的组织名称
        return new TopicRequestsResponse<MqttReply<AirportOrganizationGetResponse>>()
                .setData(MqttReply.success(new AirportOrganizationGetResponse()
                        .setOrganizationName(workspace.get().getWorkspaceName())));
    }


    /**
     * 处理设备设备绑定到组织的请求。
     *
     * @param request 包含绑定请求数据的对象，类型为 TopicRequestsRequest<AirportOrganizationBindRequest>。
     *                其中包含需要绑定的设备列表。
     * @param headers 消息头信息，类型为 MessageHeaders，用于传递额外的上下文信息。
     * @return 返回一个 TopicRequestsResponse 对象，包含绑定结果的响应数据。
     *         响应数据中包括绑定成功或失败的设备信息。
     */
    @Override
    public TopicRequestsResponse<MqttReply<AirportOrganizationBindResponse>> airportOrganizationBind(TopicRequestsRequest<AirportOrganizationBindRequest> request, MessageHeaders headers) {
        // 从请求中提取需要绑定的设备列表
        List<OrganizationBindDevice> devices = request.getData().getBindDevices();
        OrganizationBindDevice dock = null;
        OrganizationBindDevice drone = null;
        String deviceModelKey = "";
        // 遍历设备列表，区分出无人机和机库设备
        for (OrganizationBindDevice device : devices) {
            DeviceDomainEnum val = device.getDeviceModelKey().getDomain();
            if (val == DeviceDomainEnum.DOCK) {
                dock = device;
            }
            if (val == DeviceDomainEnum.DRONE) {
                deviceModelKey = device.getDeviceModelKey().getDevice();
                drone = device;
            }
        }

        // 将设备对象转换为 DTO 对象，便于后续处理
        Optional<DeviceDTO> dockOpt = bindDevice2Dto(dock);
        Optional<DeviceDTO> droneOpt = bindDevice2Dto(drone);
        List<OrganizationBindInfo> bindResult = new ArrayList<>();

        // 如果存在无人机设备，则将其与机库设备关联，并保存或更新设备信息
        String finalDeviceModelKey = deviceModelKey;
        droneOpt.ifPresent(droneDto -> {
            dockOpt.get().setChildDeviceSn(droneDto.getDeviceSn());
            deviceService.saveOrUpdateDevice2(droneDto, finalDeviceModelKey);
            boolean success = deviceService.saveOrUpdateDevice(droneDto);
            bindResult.add(success ?
                    OrganizationBindInfo.success(droneDto.getDeviceSn()) :
                    new OrganizationBindInfo(droneDto.getDeviceSn(),
                            CommonErrorEnum.DEVICE_BINDING_FAILED.getCode())
            );
        });
        // 保存或更新机库设备信息，并记录绑定结果
        deviceService.saveOrUpdateDevice2(dockOpt.get(),deviceModelKey);
        boolean success = deviceService.saveOrUpdateDevice(dockOpt.get());
        bindResult.add(success ?
                OrganizationBindInfo.success(dock.getSn()) :
                new OrganizationBindInfo(dock.getSn(),
                        CommonErrorEnum.DEVICE_BINDING_FAILED.getCode()));

        // 构造并返回绑定结果的响应对象
        return new TopicRequestsResponse<MqttReply<AirportOrganizationBindResponse>>()
                .setData(MqttReply.success(new AirportOrganizationBindResponse().setErrInfos(bindResult)));
    }

    /**
     * 将设备绑定数据对象转换为数据库实体对象。
     *
     * @param receiver
     * @return
     */
    public Optional<DeviceDTO> bindDevice2Dto(OrganizationBindDevice receiver) {
        if (receiver == null) {
            return Optional.empty();
        }

        DeviceEnum deviceModelKey = receiver.getDeviceModelKey();
        Optional<DeviceDictionaryDTO> dictionaryOpt = dictionaryService.getOneDictionaryInfoByTypeSubType(
                deviceModelKey.getDomain().getDomain(), deviceModelKey.getType().getType(),
                deviceModelKey.getSubType().getSubType());
        DeviceDTO.DeviceDTOBuilder builder = DeviceDTO.builder();

        dictionaryOpt.ifPresent(entity ->
                builder.deviceName(entity.getDeviceName())
                        .nickname(entity.getDeviceName())
                        .deviceDesc(entity.getDeviceDesc()));
        Optional<WorkspaceDTO> workspace = workspaceService.getWorkspaceNameByBindCode(receiver.getDeviceBindingCode());

        DeviceDTO dto = builder
                .workspaceId(workspace.map(WorkspaceDTO::getWorkspaceId).orElse(receiver.getOrganizationId()))
                .domain(deviceModelKey.getDomain())
                .type(deviceModelKey.getType())
                .subType(deviceModelKey.getSubType())
                .deviceSn(receiver.getSn())
                .boundStatus(true)
                .loginTime(LocalDateTime.now())
                .boundTime(LocalDateTime.now())
                .iconUrl(new DeviceIconUrl()
                        .setSelectIconUrl(IconUrlEnum.SELECT_EQUIPMENT.getUrl())
                        .setNormalIconUrl(IconUrlEnum.NORMAL_EQUIPMENT.getUrl()))
                .build();
        if (StringUtils.hasText(receiver.getDeviceCallsign())) {
            dto.setNickname(receiver.getDeviceCallsign());
        } else {
            Optional<DeviceDTO> deviceOpt = deviceService.getDeviceBySn(receiver.getSn());
            dto.setNickname(deviceOpt.map(DeviceDTO::getNickname).orElse(dto.getNickname()));
        }
        return Optional.of(dto);
    }

    /**
     * 将设备数据传输对象转换为设备绑定状态数据对象。
     * @param device
     * @return
     */
    private BindStatusRequestDevice dto2BindStatus(DeviceDTO device) {
        if (device == null) {
            return null;
        }
        return new BindStatusRequestDevice()
                .setSn(device.getDeviceSn())
                .setDeviceCallsign(device.getNickname())
                .setDeviceBindOrganization(device.getBoundStatus())
                .setOrganizationId(device.getWorkspaceId())
                .setOrganizationName(device.getWorkspaceName());
    }
}
