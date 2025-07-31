package com.skydss.dataaccess.dji.control.service.impl;

import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.dataaccess.component.mqtt.config.MqttPropertyConfiguration;
import com.dji.sdk.cloudapi.control.DrcModeEnterRequest;
import com.dji.sdk.cloudapi.control.DrcModeMqttBroker;
import com.dji.sdk.cloudapi.control.api.AbstractControlService;
import com.dji.sdk.cloudapi.device.DockModeCodeEnum;
import com.dji.sdk.cloudapi.device.OsdDockDrone;
import com.dji.sdk.cloudapi.wayline.FlighttaskProgress;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.mqtt.TopicConst;
import com.dji.sdk.mqtt.services.ServicesReplyData;
import com.dji.sdk.mqtt.services.TopicServicesResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccess.component.mqtt.model.EventsReceiver;
import com.skydss.dataaccess.component.mqtt.model.MapKeyConst;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import com.skydss.dataaccess.dji.control.model.dto.JwtAclDTO;
import com.skydss.dataaccess.dji.control.model.enums.DroneAuthorityEnum;
import com.skydss.dataaccess.dji.control.model.enums.MqttAclAccessEnum;
import com.skydss.dataaccess.dji.control.model.param.DrcConnectParam;
import com.skydss.dataaccess.dji.control.model.param.DrcModeParam;
import com.skydss.dataaccess.dji.control.service.IControlService;
import com.skydss.dataaccess.dji.control.service.IDrcService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import com.skydss.dataaccess.dji.manage.service.IDeviceService;
import com.skydss.dataaccess.dji.wayline.model.enums.WaylineJobStatusEnum;
import com.skydss.dataaccess.dji.wayline.model.enums.WaylineTaskStatusEnum;
import com.skydss.dataaccess.dji.wayline.model.param.UpdateJobParam;
import com.skydss.dataaccess.dji.wayline.service.IFlightTaskService;
import com.skydss.dataaccess.dji.wayline.service.IWaylineJobService;
import com.skydss.dataaccess.dji.wayline.service.IWaylineRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @version 1.3
 */
@Service
@Slf4j
public class DrcServiceImpl implements IDrcService {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IWaylineJobService waylineJobService;

    @Autowired
    private IFlightTaskService flighttaskService;

    @Autowired
    private IDeviceService deviceService;
    
    @Autowired
    private ObjectMapper mapper;
    
    @Autowired
    private IWebSocketMessageService webSocketMessageService;

    @Autowired
    private IControlService controlService;

    @Autowired
    private IDeviceRedisService deviceRedisService;

    @Autowired
    private IWaylineRedisService waylineRedisService;

    @Autowired
    private AbstractControlService abstractControlService;

    @Autowired
    private DjiRedisService djiRedisService;

    @Override
    public void setDrcModeInRedis(String dockSn, String clientId) {
        djiRedisService.setWithExpire(RedisConst.DRC_PREFIX + dockSn, clientId, RedisConst.DRC_MODE_ALIVE_SECOND);
    }

    @Override
    public String getDrcModeInRedis(String dockSn) {
        return (String) djiRedisService.get(RedisConst.DRC_PREFIX + dockSn);
    }

    @Override
    public Boolean delDrcModeInRedis(String dockSn) {
        return djiRedisService.del(RedisConst.DRC_PREFIX + dockSn);
    }

    @Override
    public DrcModeMqttBroker userDrcAuth(String workspaceId, String userId, String username, DrcConnectParam param) {

        // refresh token
        String clientId = param.getClientId();
        // first time
        if (!StringUtils.hasText(clientId) || !djiRedisService.checkExist(RedisConst.MQTT_ACL_PREFIX + clientId)) {
            clientId = userId + "-" + System.currentTimeMillis();
            djiRedisService.hashSet(RedisConst.MQTT_ACL_PREFIX + clientId, "", MqttAclAccessEnum.ALL.getValue());
        }

        String key = RedisConst.MQTT_ACL_PREFIX + clientId;

        try {
            djiRedisService.expireKey(key, RedisConst.DRC_MODE_ALIVE_SECOND);

            return MqttPropertyConfiguration.getMqttBrokerWithDrc(
                    clientId, username, param.getExpireSec(), Collections.emptyMap());
        } catch (RuntimeException e) {
            djiRedisService.del(key);
            throw e;
        }
    }

    /**
     * 检查进入DRC模式的条件。
     *
     * @param workspaceId 工作空间ID，用于更新任务状态时标识工作空间。
     * @param dockSn 大疆机场序列号，用于查询大疆机场状态、设备信息以及控制权限。
     *
     * 该方法的主要逻辑包括：
     * 1. 检查是否有正在进行的任务，如果有则暂停任务。
     * 2. 验证机场的当前模式是否支持进入DRC模式，并确保无人机在空中。
     * 3. 尝试获取无人机的飞行控制权限，如果失败则抛出异常。
     */
    private void checkDrcModeCondition(String workspaceId, String dockSn) {
        // 检查是否有正在进行的任务，如果有则暂停任务
        Optional<EventsReceiver<FlighttaskProgress>> runningOpt = waylineRedisService.getRunningWaylineJob(dockSn);
        if (runningOpt.isPresent() && WaylineJobStatusEnum.IN_PROGRESS == waylineJobService.getWaylineState(dockSn)) {
            flighttaskService.updateJobStatus(
                    workspaceId,
                    runningOpt.get().getBid(),
                    UpdateJobParam.builder().status(WaylineTaskStatusEnum.PAUSE).build());
        }

        // 获取机场的当前模式，并验证是否支持进入DRC模式
        DockModeCodeEnum dockMode = deviceService.getDockMode(dockSn);
        Optional<DeviceDTO> dockOpt = deviceRedisService.getDeviceOnline(dockSn);
        // 检查机场是否在线 并且 机场状态为空闲或工作状态
        if (dockOpt.isPresent() && (DockModeCodeEnum.IDLE == dockMode || DockModeCodeEnum.WORKING == dockMode)) {
            // 检查无人机是否在空中，如果不在空中则抛出异常
            Optional<OsdDockDrone> deviceOsd = deviceRedisService.getDeviceOsd(dockOpt.get().getChildDeviceSn(), OsdDockDrone.class);
            // 如果高度小于0，无人机不在空中，则抛出异常
            if (deviceOsd.isEmpty() || deviceOsd.get().getElevation() <= 0) {
                throw new RuntimeException("The drone is not in the sky and cannot enter command flight mode.");
            }
        } else {
            throw new RuntimeException("The current state of the dock does not support entering command flight mode.");
        }

        // 尝试获取无人机的飞行控制权限，如果失败则抛出异常
        HttpResultResponse result = controlService.seizeAuthority(dockSn, DroneAuthorityEnum.FLIGHT, null);
        if (HttpResultResponse.CODE_SUCCESS != result.getCode()) {
            throw new IllegalArgumentException(result.getMessage());
        }
    }


    /*
     * 进入指令飞行控制模式
     */
    @Override
    public JwtAclDTO deviceDrcEnter(String workspaceId, DrcModeParam param) {
        // 构建主题字符串，用于MQTT通信 thing/product/DockSn/drc
        String topic = TopicConst.THING_MODEL_PRE + TopicConst.PRODUCT + param.getDockSn() + TopicConst.DRC;
        String pubTopic = topic + TopicConst.DOWN; // 发布主题
        String subTopic = topic + TopicConst.UP;   // 订阅主题

        // 检查设备是否已处于DRC模式，并且客户端ID与Redis中存储的匹配
        if (deviceService.checkDockDrcMode(param.getDockSn())
                && param.getClientId().equals(this.getDrcModeInRedis(param.getDockSn()))) {
            // 如果满足条件，直接刷新ACL权限
            refreshAcl(param.getDockSn(), param.getClientId(), topic, subTopic);
            // 返回JWT ACL对象，包含订阅和发布主题
            return JwtAclDTO.builder()
                    .sub(List.of(subTopic))
                    .pub(List.of(pubTopic))
                    .build();
        }

        // 检查进入DRC模式的前提条件是否满足
        checkDrcModeCondition(workspaceId, param.getDockSn());

        // 调用SDK服务，尝试进入DRC模式
        TopicServicesResponse<ServicesReplyData> reply = abstractControlService.drcModeEnter(
                SDKManager.getDeviceSDK(param.getDockSn()),
                new DrcModeEnterRequest()
                        .setMqttBroker(MqttPropertyConfiguration.getMqttBrokerWithDrc(
                                param.getDockSn() + "-" + System.currentTimeMillis(),
                                param.getDockSn(),
                                RedisConst.DRC_MODE_ALIVE_SECOND.longValue(),
                                Map.of(MapKeyConst.ACL, objectMapper.convertValue(
                                        JwtAclDTO.builder()
                                                .pub(List.of(subTopic))
                                                .sub(List.of(pubTopic))
                                                .build(),
                                        new TypeReference<Map<String, ?>>() {
                                        }))))
                        .setHsiFrequency(1).setOsdFrequency(10));

        // 如果进入DRC模式失败，抛出异常并提示错误信息
        if (!reply.getData().getResult().isSuccess()) {
            throw new RuntimeException("SN: " + param.getDockSn() + "; Error:" + reply.getData().getResult() +
                    "; 无法进入指令飞行控制模式，请稍后重试！");
        }

        // 刷新ACL权限并返回JWT ACL对象
        refreshAcl(param.getDockSn(), param.getClientId(), pubTopic, subTopic);
        return JwtAclDTO.builder().sub(List.of(subTopic)).pub(List.of(pubTopic)).build();
    }

    /**
     * 退出指令飞行控制模式
     *
     * @param workspaceId 工作空间ID，用于标识设备所属的工作空间
     * @param param 包含设备信息的参数对象，用于获取设备序列号等信息
     * @throws RuntimeException 如果设备不在飞行控制模式或退出模式失败，则抛出运行时异常
     */
    @Override
    public void deviceDrcExit(String workspaceId, DrcModeParam param) {
        // 检查设备是否已处于DRC模式
        if (!deviceService.checkDockDrcMode(param.getDockSn())) {
            throw new RuntimeException("The dock is not in flight control mode.");
        }

        // 调用SDK退出指令飞行控制模式并处理回复
        TopicServicesResponse<ServicesReplyData> reply =
                abstractControlService.drcModeExit(SDKManager.getDeviceSDK(param.getDockSn()));

        // 如果退出飞行控制模式失败，则抛出异常
        if (!reply.getData().getResult().isSuccess()) {
            throw new RuntimeException("SN: " + param.getDockSn() + "; Error:" +
                    reply.getData().getResult() + "; Failed to exit command flight control mode, please try again later!");
        }

        // 尝试从Redis中获取暂停的航线作业ID，并恢复作业
        String jobId = waylineRedisService.getPausedWaylineJobId(param.getDockSn());
        if (StringUtils.hasText(jobId)) {
            flighttaskService.updateJobStatus(workspaceId, jobId, UpdateJobParam.builder().status(WaylineTaskStatusEnum.RESUME).build());
        }

        // 从Redis中删除设备的飞行控制模式信息和客户端的MQTT权限信息
        this.delDrcModeInRedis(param.getDockSn());
        djiRedisService.del(RedisConst.MQTT_ACL_PREFIX + param.getClientId());
    }

    /**
     * 刷新指定客户端的ACL（访问控制列表）权限。
     *
     * 该方法会将指定的发布和订阅主题权限存储到Redis中，并设置过期时间。
     * 权限通过clientId进行匹配，具体实现参考EMQX的Redis ACL机制。
     *
     * @param dockSn   设备或对接点的唯一标识，用于设置DRC模式。
     * @param clientId 客户端ID，用于标识MQTT客户端，作为Redis中ACL键的一部分。
     * @param pubTopic 发布主题，表示客户端允许发布的主题。
     * @param subTopic 订阅主题，表示客户端允许订阅的主题。
     */
    private void refreshAcl(String dockSn, String clientId, String pubTopic, String subTopic) {
        // 设置DRC模式到Redis中，确保设备状态同步。
        this.setDrcModeInRedis(dockSn, clientId);

        // 构造Redis中ACL的键，格式为 mqtt_acl:[clientId]。
        String key = RedisConst.MQTT_ACL_PREFIX + clientId;

        // 将发布主题及其对应的权限写入Redis哈希表。
        djiRedisService.hashSet(key, pubTopic, MqttAclAccessEnum.PUB.getValue());

        // 将订阅主题及其对应的权限写入Redis哈希表。
        djiRedisService.hashSet(key, subTopic, MqttAclAccessEnum.SUB.getValue());

        // 设置Redis键的过期时间，确保ACL权限不会永久存在。
        djiRedisService.expireKey(key, RedisConst.DRC_MODE_ALIVE_SECOND);
    }

}
