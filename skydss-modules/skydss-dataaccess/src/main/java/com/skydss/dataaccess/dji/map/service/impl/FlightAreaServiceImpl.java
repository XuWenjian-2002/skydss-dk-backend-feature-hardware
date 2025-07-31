package com.skydss.dataaccess.dji.map.service.impl;

import com.dji.sdk.cloudapi.flightarea.*;
import com.dji.sdk.cloudapi.flightarea.api.AbstractFlightAreaService;
import com.dji.sdk.cloudapi.map.*;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.events.TopicEventsRequest;
import com.dji.sdk.mqtt.events.TopicEventsResponse;
import com.dji.sdk.mqtt.requests.TopicRequestsRequest;
import com.dji.sdk.mqtt.requests.TopicRequestsResponse;
import com.dji.sdk.mqtt.services.ServicesReplyData;
import com.dji.sdk.mqtt.services.TopicServicesResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccess.common.error.CommonErrorEnum;
import com.skydss.dataaccess.component.oss.model.OssConfiguration;
import com.skydss.dataaccess.component.oss.service.impl.OssServiceContext;
import com.skydss.dataaccess.component.websocket.model.BizCodeEnum;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.dto.TelemetryDTO;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import com.skydss.dataaccess.dji.map.model.dto.*;
import com.skydss.dataaccess.dji.map.model.enums.FlightAreaGeometryTypeEnum;
import com.skydss.dataaccess.dji.map.model.enums.FlightAreaOpertaionEnum;
import com.skydss.dataaccess.dji.map.model.param.PostFlightAreaParam;
import com.skydss.dataaccess.dji.map.model.param.PutFlightAreaParam;
import com.skydss.dataaccess.dji.map.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @version 1.9
 */
@Service
@Transactional
@Slf4j
public class FlightAreaServiceImpl extends AbstractFlightAreaService implements IFlightAreaService {

    @Autowired
    private IFlightAreaPropertyServices flightAreaPropertyServices;

    @Autowired
    private IGroupService groupService;

    @Autowired
    private IWorkspaceElementService workspaceElementService;

    @Autowired
    private IDeviceRedisService deviceRedisService;

    @Autowired
    private SDKFlightAreaService abstractFlightAreaService;

    @Autowired
    private IFlightAreaFileService flightAreaFileService;

    @Autowired
    private IDeviceFlightAreaService deviceFlightAreaService;

    @Autowired
    private OssServiceContext ossServiceContext;

    @Autowired
    private IWebSocketMessageService webSocketMessageService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public Optional<FlightAreaDTO> getFlightAreaByAreaId(String areaId) {
        List<FlightAreaPropertyDTO> properties = flightAreaPropertyServices.getPropertyByElementIds(List.of(areaId));
        if (CollectionUtils.isEmpty(properties)) {
            return Optional.empty();
        }
        Optional<GroupElementDTO> elementOpt = workspaceElementService.getElementByElementId(areaId);
        return elementOpt.map(groupElementDTO -> this.element2FlightArea(objectMapper.convertValue(groupElementDTO, MapGroupElement.class), properties.get(0)));
    }

    @Override
    public List<FlightAreaDTO> getFlightAreaList(String workspaceId) {
        Optional<List<GetMapElementsResponse>> elementsOpt = groupService.getCustomGroupByWorkspaceId(workspaceId)
                .map(group -> workspaceElementService.getAllGroupsByWorkspaceId(workspaceId, group.getId(), null));
        if (elementsOpt.isEmpty()) {
            return Collections.emptyList();
        }
        List<MapGroupElement> elements = elementsOpt.get().get(0).getElements();
        Map<String, FlightAreaPropertyDTO> propertyMap = flightAreaPropertyServices.getPropertyByElementIds(
                elements.stream().map(MapGroupElement::getId).collect(Collectors.toList()))
                .stream().collect(Collectors.toMap(FlightAreaPropertyDTO::getElementId, property -> property));
        return elements.stream().map(element -> this.element2FlightArea(element, propertyMap.get(element.getId()))).collect(Collectors.toList());
    }

    @Override
    public void createFlightArea(String workspaceId, String username, PostFlightAreaParam param) {
        Optional<GetMapElementsResponse> groupOpt = groupService.getCustomGroupByWorkspaceId(workspaceId);
        if (groupOpt.isEmpty()) {
            throw new RuntimeException("The custom flight area group does not exist, please create it first.");
        }
        ElementGeometryType geometry = param.getContent().getGeometry();
        String type = geometry.getType();
        ElementResourceTypeEnum typeEnum;
        FlightAreaPropertyDTO property = new FlightAreaPropertyDTO();
        property.setType(param.getType());
        property.setStatus(true);
        property.setElementId(param.getId());
        if (GeometrySubTypeEnum.CIRCLE.getSubType().equals(type)) {
            ElementCircleGeometry circleGeometry = (ElementCircleGeometry) geometry;
            property.setRadius(circleGeometry.getRadius());
            property.setSubType(GeometrySubTypeEnum.find(type));
            typeEnum = ElementResourceTypeEnum.find(ElementResourceTypeEnum.POINT.getTypeName());
            param.getContent().setGeometry(new ElementPointGeometry().setCoordinates(circleGeometry.getCoordinates()));
        } else {
            typeEnum = ElementResourceTypeEnum.find(type);
        }
        HttpResultResponse response = workspaceElementService.saveElement(workspaceId, groupOpt.get().getId(),
                new CreateMapElementRequest().setId(param.getId()).setName(param.getName())
                        .setResource(new ElementResource()
                                .setUsername(username)
                                .setType(typeEnum)
                                .setContent(new ElementContent()
                                        .setGeometry(param.getContent().getGeometry())
                                        .setProperties(param.getContent().getProperties()))), false);
        if (HttpResultResponse.CODE_FAILED == response.getCode()) {
            throw new RuntimeException(response.getMessage());
        }

        int id = flightAreaPropertyServices.saveProperty(property);
        if (id <= 0) {
            throw new RuntimeException("Failed to save flight area properties.");
        }
        flightAreaFileService.setNonLatestByWorkspaceId(workspaceId);

        webSocketMessageService.sendBatch(workspaceId, BizCodeEnum.FLIGHT_AREAS_UPDATE.getCode(),
                FlightAreaWs.builder()
                        .operation(FlightAreaOpertaionEnum.ADD)
                        .areaId(param.getId())
                        .username(username)
                        .type(param.getType())
                        .name(param.getName())
                        .updateTime(System.currentTimeMillis())
                        .createTime(System.currentTimeMillis())
                        .content(FlightAreaContent.builder().geometry(geometry).properties(param.getContent().getProperties()).build())
                        .status(true)
                        .build());
    }

    @Override
    /**
     * 同步飞行区域信息到指定的工作空间
     *
     * @param workspaceId 工作空间ID，用于确认设备所属的工作空间
     * @param deviceSns 设备序列号列表，用于指定需要同步飞行区域的设备
     * @throws RuntimeException 如果设备不在线、不属于指定的工作空间或飞行区域更新失败
     */
    public void syncFlightArea(String workspaceId, List<String> deviceSns) {
        // 遍历设备序列号列表，逐个处理每个设备
        for (String deviceSn : deviceSns) {
            // 获取在线设备信息，如果设备不在线或不属于指定的工作空间，则抛出异常
            Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(deviceSn);
            if (deviceOpt.isEmpty() || !workspaceId.equals(deviceOpt.get().getWorkspaceId())) {
                throw new RuntimeException(CommonErrorEnum.ILLEGAL_ARGUMENT.getMessage());
            }

            // 更新飞行区域信息，如果更新失败，则抛出异常
            TopicServicesResponse<ServicesReplyData> response = abstractFlightAreaService.flightAreasUpdate(SDKManager.getDeviceSDK(deviceSn));
            if (!response.getData().getResult().isSuccess()) {
                throw new RuntimeException(response.getData().getResult().getMessage());
            }
        }

        // 调用打包飞行区域信息的方法，进一步处理同步后的数据
        packageFlightArea(workspaceId);
    }

    @Override
    public FlightAreaFileDTO packageFlightArea(String workspaceId) {
        List<FlightAreaDTO> flightAreas = getFlightAreaList(workspaceId);
        return flightAreaFileService.packageFlightAreaFile(workspaceId, flightAreas);
    }

    @Override
    public void deleteFlightArea(String workspaceId, String areaId) {
        HttpResultResponse response = workspaceElementService.deleteElement(workspaceId, areaId, false);
        if (HttpResultResponse.CODE_SUCCESS !=response.getCode()) {
            throw new RuntimeException(response.getMessage());
        }
        int id = flightAreaPropertyServices.deleteProperty(areaId);
        if (id <= 0) {
            throw new RuntimeException("Failed to delete the flight area property.");
        }
        flightAreaFileService.setNonLatestByWorkspaceId(workspaceId);
        webSocketMessageService.sendBatch(workspaceId, BizCodeEnum.FLIGHT_AREAS_UPDATE.getCode(),
                FlightAreaWs.builder()
                        .operation(FlightAreaOpertaionEnum.DELETE)
                        .areaId(areaId)
                        .build());
    }

    @Override
    public void updateFlightArea(String workspaceId, String areaId, PutFlightAreaParam param) {
        Float radius = null;
        if (Objects.nonNull(param.getContent())) {
            ElementGeometryType geometry = param.getContent().getGeometry();
            FlightAreaGeometryTypeEnum typeEnum = FlightAreaGeometryTypeEnum.find(geometry.getType());
            if (FlightAreaGeometryTypeEnum.CIRCLE == typeEnum) {
                radius = ((ElementCircleGeometry) geometry).getRadius();
                geometry = new ElementPointGeometry().setCoordinates(((ElementCircleGeometry) geometry).getCoordinates());
            }
            Optional<GroupElementDTO> elementOpt = workspaceElementService.getElementByElementId(areaId);
            if (elementOpt.isEmpty() || !elementOpt.get().getResource().getType().getTypeName().equals(geometry.getType())) {
                throw new RuntimeException(CommonErrorEnum.ILLEGAL_ARGUMENT.getMessage());
            }
            workspaceElementService.updateElement(workspaceId, areaId,
                    new UpdateMapElementRequest()
                            .setName(param.getName())
                            .setContent(new ElementContent()
                                    .setProperties(param.getContent().getProperties())
                                    .setGeometry(geometry)),
                    null, false);
        }

        int id = flightAreaPropertyServices.updateProperty(FlightAreaPropertyUpdate.builder()
                .elementId(areaId).status(param.getStatus()).radius(radius).build());
        if (id <= 0) {
            throw new RuntimeException("Failed to update flight area properties.");
        }
        flightAreaFileService.setNonLatestByWorkspaceId(workspaceId);
        Optional<FlightAreaDTO> areaOpt = getFlightAreaByAreaId(areaId);
        areaOpt.ifPresent(area -> webSocketMessageService.sendBatch(workspaceId,
                BizCodeEnum.FLIGHT_AREAS_UPDATE.getCode(),
                FlightAreaWs.builder()
                        .operation(FlightAreaOpertaionEnum.UPDATE)
                        .areaId(areaId)
                        .name(area.getName())
                        .content(area.getContent())
                        .status(area.getStatus())
                        .type(area.getType())
                        .username(area.getUsername())
                        .createTime(area.getCreateTime())
                        .updateTime(area.getUpdateTime())
                        .build()));

    }

    /**
     * 处理自定义飞行区文件同步状态的方法。
     *
     * @param request 包含飞行区同步状态数据的请求对象
     * @param headers 消息的头部信息，用于 {@link Message} 对象
     * @return 返回一个 TopicEventsResponse<MqttReply> 对象，表示处理结果
     */
    @Override
    public TopicEventsResponse<MqttReply> flightAreasSyncProgress(TopicEventsRequest<FlightAreasSyncProgress> request, MessageHeaders headers) {
        // 根据网关地址获取在线设备信息
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(request.getGateway());
        if (deviceOpt.isEmpty()) {
            // 如果设备不在线，记录警告日志并返回 null
            log.warn("方法: flight_areas_sync_progress. 设备不在线。");
            return null;
        }

        // 获取请求中的飞行区同步状态数据
        FlightAreasSyncProgress data = request.getData();
        String workspaceId = deviceOpt.get().getWorkspaceId();

        // 构建 DeviceFlightAreaDTO 对象，用于更新或保存设备的飞行区同步状态
        DeviceFlightAreaDTO deviceFlightArea = DeviceFlightAreaDTO.builder()
                .deviceSn(request.getGateway()) // 设备序列号
                .workspaceId(workspaceId) // 工作空间 ID
                .syncStatus(data.getStatus()) // 同步状态
                .syncCode(data.getReason()) // 同步原因
                .build();
        // 更新或保存设备的飞行区同步状态
        deviceFlightAreaService.updateOrSaveDeviceFile(deviceFlightArea);

        // 通过 WebSocket 发送批量消息，通知前端飞行区同步状态的变化
        webSocketMessageService.sendBatch(workspaceId, BizCodeEnum.FLIGHT_AREAS_SYNC_PROGRESS.getCode(),
                FlightAreaNotifyDTO.builder()
                        .sn(request.getGateway()) // 设备序列号
                        .result(data.getReason().getReason()) // 同步结果
                        .message(data.getReason().getMsg()) // 同步消息
                        .status(data.getStatus().getStatus()) // 同步状态
                        .build());

        // 返回一个空的 TopicEventsResponse 对象，表示处理完成
        return new TopicEventsResponse<>();
    }

    /**
     * 自定义飞行区告警信息推送
     *
     * @param request 包含无人机位置信息的请求数据
     * @param headers 消息的头部信息，用于处理消息相关的元数据
     * @return 返回一个包含回复信息的响应对象，如果不需要回复或回复为空，则返回null或空响应对象
     */
    @Override
    public TopicEventsResponse<MqttReply> flightAreasDroneLocation(TopicEventsRequest<FlightAreasDroneLocation> request, MessageHeaders headers) {
        // 获取设备在线状态
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(request.getGateway());
        if (deviceOpt.isEmpty()) {
            // 如果设备不在线，则记录日志并返回null
            log.warn("method: flight_areas_drone_location. Dock is offline.");
            return null;
        }
        // 检查是否有无人机位置信息
        if (request.getData().getDroneLocations().isEmpty()) {
            // 如果没有无人机位置信息，则返回一个空的响应对象
            return new TopicEventsResponse<>();
        }
        // 发送无人机位置信息给WebSocket，以推送告警信息
        webSocketMessageService.sendBatch(deviceOpt.get().getWorkspaceId(), BizCodeEnum.FLIGHT_AREAS_DRONE_LOCATION.getCode(),
                TelemetryDTO.<FlightAreasDroneLocation>builder().sn(deviceOpt.get().getChildDeviceSn()).host(request.getData()).build());
        // 返回一个空的响应对象，表示信息已处理
        return new TopicEventsResponse<>();
    }

    /**
     * 处理自定义飞行区文件获取消息
     * @param request  data
     * @param headers  The headers for a {@link Message}.
     * @return requests_reply
     */
    @Override
    public TopicRequestsResponse<MqttReply<FlightAreasGetResponse>> flightAreasGet(TopicRequestsRequest<FlightAreasGetRequest> request, MessageHeaders headers) {
        // 根据网关地址获取在线设备信息
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(request.getGateway());
        if (deviceOpt.isEmpty()) {
            return null;
        }
        DeviceDTO device = deviceOpt.get();
        // 根据设备信息获取飞行区域信息
        Optional<DeviceFlightAreaDTO> flightAreaOpt = deviceFlightAreaService.getDeviceFlightAreaByDevice(device.getWorkspaceId(), device.getDeviceSn());
        Optional<FlightAreaFileDTO> fileOpt = Optional.empty();
        // 如果存在飞行区域信息，则获取对应的飞行区域文件信息
        if (flightAreaOpt.isPresent()) {
            fileOpt = flightAreaFileService.getFlightAreaFileByFileId(flightAreaOpt.get().getFileId());
        }
        FlightAreaFileDTO file = fileOpt.orElse(null);
        // 如果飞行区域信息或文件信息为空，则打包飞行区域并上传
        if (flightAreaOpt.isEmpty() || fileOpt.isEmpty()) {
            file = packageFlightArea(device.getWorkspaceId());
        }
        // 构建并返回飞行区域获取响应
        return new TopicRequestsResponse<MqttReply<FlightAreasGetResponse>>().setData(
                MqttReply.success(new FlightAreasGetResponse().setFiles(
                        List.of(new FlightAreaGetFile()
                                .setName(file.getName())
                                .setSize(file.getSize())
                                .setChecksum(file.getSign())
                                .setUrl(ossServiceContext.getObjectUrl(OssConfiguration.bucket, file.getObjectKey()).toString())
                        ))));
    }

    private FlightAreaDTO element2FlightArea(MapGroupElement element, FlightAreaPropertyDTO property) {
        FlightAreaDTO.FlightAreaDTOBuilder builder = FlightAreaDTO.builder()
                .areaId(element.getId())
                .name(element.getName())
                .createTime(element.getCreateTime())
                .updateTime(element.getUpdateTime())
                .username(element.getResource().getUsername())
                .content(FlightAreaContent.builder()
                        .properties(element.getResource().getContent().getProperties())
                        .geometry(element.getResource().getContent().getGeometry())
                        .build());
        if (Objects.isNull(property)) {
            return builder.build();
        }
        FlightAreaDTO flightArea = builder.type(property.getType()).status(property.getStatus()).build();
        if (GeometrySubTypeEnum.CIRCLE == property.getSubType()) {
            ElementPointGeometry point = (ElementPointGeometry) flightArea.getContent().getGeometry();
            flightArea.getContent().setGeometry(new ElementCircleGeometry()
                    .setRadius(property.getRadius())
                    .setCoordinates(new Double[]{point.getCoordinates()[0], point.getCoordinates()[1]}));
        }
        return flightArea;
    }
}
