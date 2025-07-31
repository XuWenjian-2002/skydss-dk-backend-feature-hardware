package com.skydss.dataaccess.dji.log.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dji.sdk.cloudapi.log.*;
import com.dji.sdk.cloudapi.log.api.AbstractLogService;
import com.dji.sdk.cloudapi.storage.StsCredentialsResponse;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.Pagination;
import com.dji.sdk.common.PaginationData;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.events.EventsDataRequest;
import com.dji.sdk.mqtt.events.TopicEventsRequest;
import com.dji.sdk.mqtt.events.TopicEventsResponse;
import com.dji.sdk.mqtt.services.ServicesReplyData;
import com.dji.sdk.mqtt.services.TopicServicesResponse;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.dataaccess.component.mqtt.model.EventsReceiver;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.component.websocket.model.BizCodeEnum;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import com.skydss.dataaccess.dji.log.dao.IDeviceLogsMapper;
import com.skydss.dataaccess.dji.log.model.dto.*;
import com.skydss.dataaccess.dji.log.model.enums.DeviceLogsStatusEnum;
import com.skydss.dataaccess.dji.log.model.param.DeviceLogsCreateParam;
import com.skydss.dataaccess.dji.log.model.param.DeviceLogsQueryParam;
import com.skydss.dataaccess.dji.log.service.IDeviceLogsService;
import com.skydss.dataaccess.dji.log.service.ILogsFileService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.entity.DeviceLogsEntity;
import com.skydss.dataaccess.dji.manage.model.enums.UserTypeEnum;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import com.skydss.dataaccess.dji.manage.service.ITopologyService;
import com.skydss.dataaccess.dji.storage.service.IStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.net.URL;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @version 1.2
 */
@Service
@Transactional
@Slf4j
public class DeviceLogsServiceImpl extends AbstractLogService implements IDeviceLogsService {

    private static final String LOGS_FILE_SUFFIX = ".tar";

    @Autowired
    private IDeviceLogsMapper mapper;

    @Autowired
    private ITopologyService topologyService;

    @Autowired
    private ILogsFileService logsFileService;

    @Autowired
    private IStorageService storageService;

    @Autowired
    private IWebSocketMessageService webSocketMessageService;

    @Autowired
    private IDeviceRedisService deviceRedisService;


    @Autowired
    private DjiRedisService djiRedisService;

    @Override
    public PaginationData<DeviceLogsDTO> getUploadedLogs(String deviceSn, DeviceLogsQueryParam param) {
        LambdaQueryWrapper<DeviceLogsEntity> queryWrapper = new LambdaQueryWrapper<DeviceLogsEntity>()
                .eq(DeviceLogsEntity::getDeviceSn, deviceSn)
                .between(Objects.nonNull(param.getBeginTime()) && Objects.nonNull(param.getEndTime()),
                        DeviceLogsEntity::getCreateTime, param.getBeginTime(), param.getEndTime())
                .eq(Objects.nonNull(param.getStatus()), DeviceLogsEntity::getStatus, param.getStatus())
                .like(StringUtils.hasText(param.getLogsInformation()),
                        DeviceLogsEntity::getLogsInfo, param.getLogsInformation())
                .orderByDesc(DeviceLogsEntity::getCreateTime);

        Page<DeviceLogsEntity> pagination = mapper.selectPage(new Page<>(param.getPage(), param.getPageSize()), queryWrapper);

        List<DeviceLogsDTO> deviceLogsList = pagination.getRecords().stream().map(this::entity2Dto).collect(Collectors.toList());

        return new PaginationData<DeviceLogsDTO>(deviceLogsList, new Pagination(pagination.getCurrent(), pagination.getSize(), pagination.getTotal()));
    }

    /**
     * 获取设备可以实时上传的日志文件列表。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param deviceSn 设备序列号
     * @param domainList 日志模块列表，指定需要获取日志的模块
     * @return 返回一个HttpResultResponse对象，包含日志信息或错误信息
     */
    @Override
    public HttpResultResponse getRealTimeLogs(String deviceSn, List<LogModuleEnum> domainList) {
        // 检查设备是否在线
        boolean exist = deviceRedisService.checkDeviceOnline(deviceSn);
        if (!exist) {
            return HttpResultResponse.error("Device is offline.");
        }

        // 调用服务获取文件上传列表
        TopicServicesResponse<ServicesReplyData<FileUploadListResponse>> response = fileuploadList(SDKManager.getDeviceSDK(deviceSn), new FileUploadListRequest().setModuleList(domainList));

        // 为每个文件设置设备序列号，如果未设置的话
        for (FileUploadListFile file : response.getData().getOutput().getFiles()) {
            if (file.getDeviceSn().isBlank()) {
                file.setDeviceSn(deviceSn);
            }
        }

        // 返回成功响应，包含日志文件列表
        return HttpResultResponse.success(response.getData().getOutput());
    }

    @Override
    public String insertDeviceLogs(String bid, String username, String deviceSn, DeviceLogsCreateParam param) {
        DeviceLogsEntity entity = DeviceLogsEntity.builder()
                .deviceSn(deviceSn)
                .username(username)
//                .happenTime(param.getHappenTime())
                .happenTime(System.currentTimeMillis())
                .logsInfo(Objects.requireNonNullElse(param.getLogsInformation(), ""))
                .logsId(bid)
                .status(DeviceLogsStatusEnum.UPLOADING.getVal())
                .build();
        boolean insert = mapper.insert(entity) > 0;
        if (!insert) {
            return "";
        }
        for (FileUploadStartFile file : param.getFiles()) {
            insert = logsFileService.insertFile(file, entity.getLogsId());
            if (!insert) {
                return "";
            }
        }

        return bid;
    }

    /**
     * 向网关发起日志上传请求。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param username 用户名
     * @param deviceSn 设备序列号
     * @param param 日志上传参数
     * @return 返回一个HttpResultResponse对象，包含上传结果或错误信息
     */
    @Override
    public HttpResultResponse pushFileUpload(String username, String deviceSn, DeviceLogsCreateParam param) {
        // 获取存储服务的STS临时凭证
        StsCredentialsResponse stsCredentials = storageService.getSTSCredentials();
        // 更新凭证的过期时间，提前60秒过期以确保安全性
        stsCredentials.getCredentials().setExpire(System.currentTimeMillis() + (stsCredentials.getCredentials().getExpire() - 60) * 1000);

        // 将STS凭证封装为日志上传所需的DTO对象
        LogsUploadCredentialsDTO credentialsDTO = new LogsUploadCredentialsDTO(stsCredentials);

        // 设置文件的存储路径（ObjectKey），每个文件生成唯一的随机名称
        List<FileUploadStartFile> files = param.getFiles();
        files.forEach(file -> file.setObjectKey(credentialsDTO.getObjectKeyPrefix() + "/" + UUID.randomUUID() + LOGS_FILE_SUFFIX));

        // 将文件列表设置到上传参数中
        credentialsDTO.setParams(new FileUploadStartParam().setFiles(files));

        // 调用抽象日志服务的fileuploadStart方法，发起文件上传请求
        TopicServicesResponse<ServicesReplyData> response = fileuploadStart(
                SDKManager.getDeviceSDK(deviceSn), new FileUploadStartRequest()
                        .setCredentials(stsCredentials.getCredentials()) // 设置STS凭证
                        .setBucket(stsCredentials.getBucket()) // 设置存储桶名称
                        .setEndpoint(stsCredentials.getEndpoint()) // 设置存储服务的访问端点
                        .setFileStoreDir(stsCredentials.getObjectKeyPrefix()) // 设置文件存储目录
                        .setProvider(stsCredentials.getProvider()) // 设置存储服务提供商
                        .setRegion(stsCredentials.getRegion()) // 设置存储区域
                        .setParams(new FileUploadStartParam().setFiles(files))); // 设置文件上传参数

        // 如果上传请求失败，返回错误响应
        if (!response.getData().getResult().isSuccess()) {
            return HttpResultResponse.error(response.getData().getResult());
        }

        // 插入设备日志记录，并获取日志ID
        String id = this.insertDeviceLogs(response.getBid(), username, deviceSn, param);

        // 将日志上传状态保存到Redis缓存中
        djiRedisService.hashSet(RedisConst.LOGS_FILE_PREFIX + deviceSn, id, LogsOutputProgressDTO.builder().logsId(id).build());

        // 返回成功响应
        return HttpResultResponse.success();
    }

    /**
     * 上传状态更新 取消日志文件上传。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param deviceSn 设备的唯一序列号，用于标识目标设备。
     * @param param    文件上传更新请求对象，包含更新文件的相关信息。
     * @return 返回一个HttpResultResponse对象，表示操作结果。
     */
    @Override
    public HttpResultResponse pushUpdateFile(String deviceSn, FileUploadUpdateRequest param) {
        // 调用抽象日志服务的上传状态更新方法，获取服务响应。
        TopicServicesResponse<ServicesReplyData> response = fileuploadUpdate(SDKManager.getDeviceSDK(deviceSn), param);

        // 检查服务响应中的结果是否成功。
        if (!response.getData().getResult().isSuccess()) {
            // 如果结果失败，返回包含错误信息的HttpResultResponse。
            return HttpResultResponse.error(response.getData().getResult());
        }

        // 如果结果成功，返回成功的HttpResultResponse。
        return HttpResultResponse.success();
    }

    @Override
    public void deleteLogs(String deviceSn, String logsId) {
        mapper.delete(new LambdaUpdateWrapper<DeviceLogsEntity>()
                .eq(DeviceLogsEntity::getLogsId, logsId).eq(DeviceLogsEntity::getDeviceSn, deviceSn));
        logsFileService.deleteFileByLogsId(logsId);
    }

    /**
     * 处理文件上传进度通知。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param request 事件请求对象，包含文件上传进度的相关信息。
     * @param headers 消息头对象，包含消息的元数据（当前未使用）。
     * @return 返回一个TopicEventsResponse对象，包含MQTT回复数据。
     *         如果处理失败或设备不在线，可能返回null。
     */
    @Override
    public TopicEventsResponse<MqttReply> fileuploadProgress(TopicEventsRequest<EventsDataRequest<FileUploadProgress>> request, MessageHeaders headers) {
        // 初始化WebSocket数据接收对象，用于后续通知前端。
        EventsReceiver<LogsOutputProgressDTO> webSocketData = new EventsReceiver<>();
        webSocketData.setBid(request.getBid());
        webSocketData.setSn(request.getGateway());

        // 检查设备是否在线，如果设备不在线则直接返回null。
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(request.getGateway());
        if (deviceOpt.isEmpty()) {
            return null;
        }

        DeviceDTO device = deviceOpt.get();
        String key = RedisConst.LOGS_FILE_PREFIX + request.getGateway();

        try {
            // 获取文件上传进度数据并记录日志。
            FileUploadProgress output = request.getData().getOutput();
            log.info("Logs upload progress: {}", output.toString());

            LogsOutputProgressDTO progress;
            boolean exist = djiRedisService.checkExist(key);

            // 如果Redis中不存在该任务的缓存且上传未结束，则初始化一个新的进度对象。
            if (!exist && !output.getStatus().isEnd()) {
                progress = LogsOutputProgressDTO.builder().logsId(request.getBid()).build();
                djiRedisService.hashSet(key, request.getBid(), progress);
            }
            // 如果Redis中已存在该任务的缓存，则从Redis中获取进度对象。
            else if (exist) {
                progress = (LogsOutputProgressDTO) djiRedisService.hashGet(key, request.getBid());
            }
            // 其他情况初始化一个空的进度对象。
            else {
                progress = LogsOutputProgressDTO.builder().build();
            }
            progress.setStatus(output.getStatus());

            // 如果文件列表为空，删除该任务的缓存。
            List<FileUploadProgressFile> fileReceivers = output.getExt().getFiles();
            if (CollectionUtils.isEmpty(fileReceivers)) {
                djiRedisService.del(key);
            }

            // 刷新缓存中的文件上传进度信息。
            List<LogsProgressDTO> fileProgressList = new ArrayList<>();
            fileReceivers.forEach(file -> {
                LogFileProgress logsProgress = file.getProgress();

                // 如果文件未指定设备序列号，则根据模块类型自动填充。
                if (!StringUtils.hasText(file.getDeviceSn())) {
                    if (LogModuleEnum.DOCK == file.getModule()) {
                        file.setDeviceSn(request.getGateway());
                    } else if (LogModuleEnum.DRONE == file.getModule()) {
                        file.setDeviceSn(device.getChildDeviceSn());
                    }
                }

                // 构建每个文件的上传进度信息。
                fileProgressList.add(LogsProgressDTO.builder()
                        .deviceSn(file.getDeviceSn())
                        .deviceModelDomain(file.getModule().getDomain())
                        .result(logsProgress.getResult())
                        .status(logsProgress.getStatus().getStatus())
                        .uploadRate(logsProgress.getUploadRate())
                        .progress(((logsProgress.getCurrentStep() - 1) * 100 + logsProgress.getProgress()) / logsProgress.getTotalStep())
                        .build());
            });
            progress.setFiles(fileProgressList);
            webSocketData.setOutput(progress);

            // 更新Redis中的任务缓存。
            djiRedisService.hashSet(RedisConst.LOGS_FILE_PREFIX + request.getGateway(), request.getBid(), progress);

            // 如果任务结束，删除缓存并更新日志状态和文件信息。
            if (output.getStatus().isEnd()) {
                djiRedisService.del(key);
                updateLogsStatus(request.getBid(), DeviceLogsStatusEnum.find(output.getStatus()).getVal());

                fileReceivers.forEach(file -> logsFileService.updateFile(request.getBid(), file));
            }
        } catch (NullPointerException e) {
            // 捕获空指针异常，更新日志状态为失败并删除缓存。
            this.updateLogsStatus(request.getBid(), DeviceLogsStatusEnum.FAILED.getVal());
            djiRedisService.del(key);
        }

        // 通过WebSocket通知前端文件上传进度。
        webSocketMessageService.sendBatch(device.getWorkspaceId(), UserTypeEnum.WEB.getVal(),
                BizCodeEnum.FILE_UPLOAD_PROGRESS.getCode(), webSocketData);

        // 返回成功的MQTT回复。
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }

    @Override
    public void updateLogsStatus(String logsId, Integer value) {

        mapper.update(DeviceLogsEntity.builder().status(value).build(),
                new LambdaUpdateWrapper<DeviceLogsEntity>().eq(DeviceLogsEntity::getLogsId, logsId));
        if (DeviceLogsStatusEnum.DONE.getVal() == value) {
            logsFileService.updateFileUploadStatus(logsId, true);
        }
    }

    @Override
    public URL getLogsFileUrl(String logsId, String fileId) {
        return logsFileService.getLogsFileUrl(logsId, fileId);
    }

    private DeviceLogsDTO entity2Dto(DeviceLogsEntity entity) {
        if (Objects.isNull(entity)) {
            return null;
        }
        String key = RedisConst.LOGS_FILE_PREFIX + entity.getDeviceSn();
        LogsOutputProgressDTO progress = null;
        if (djiRedisService.hashCheck(key, entity.getLogsId())) {
            progress = (LogsOutputProgressDTO) djiRedisService.hashGet(key, entity.getLogsId());
        }

        return DeviceLogsDTO.builder()
                .logsId(entity.getLogsId())
                .createTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(entity.getCreateTime()), ZoneId.systemDefault()))
                .happenTime(Objects.isNull(entity.getHappenTime()) ?
                        null : LocalDateTime.ofInstant(Instant.ofEpochMilli(entity.getHappenTime()), ZoneId.systemDefault()))
                .status(entity.getStatus())
                .logsInformation(entity.getLogsInfo())
                .userName(entity.getUsername())
                .deviceLogs(LogsFileUploadListDTO.builder().files(logsFileService.getLogsFileByLogsId(entity.getLogsId())).build())
                .logsProgress(Objects.requireNonNullElse(progress, new LogsOutputProgressDTO()).getFiles())
                .deviceTopo(topologyService.getDeviceTopologyByGatewaySn(entity.getDeviceSn()).orElse(null))
                .build();
    }
}
