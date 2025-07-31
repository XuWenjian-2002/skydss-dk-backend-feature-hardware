package com.skydss.dataaccess.dji.media.service.impl;

import com.dji.sdk.cloudapi.media.*;
import com.dji.sdk.cloudapi.media.api.AbstractMediaService;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.events.TopicEventsRequest;
import com.dji.sdk.mqtt.events.TopicEventsResponse;
import com.dji.sdk.mqtt.services.ServicesReplyData;
import com.dji.sdk.mqtt.services.TopicServicesResponse;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.dataaccess.common.error.CommonErrorEnum;
import com.skydss.dataaccess.component.oss.model.OssConfiguration;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.component.websocket.model.BizCodeEnum;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.enums.UserTypeEnum;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import com.skydss.dataaccess.dji.media.model.MediaFileCountDTO;
import com.skydss.dataaccess.dji.media.model.MediaFileDTO;
import com.skydss.dataaccess.dji.media.service.IFileService;
import com.skydss.dataaccess.dji.media.service.IMediaRedisService;
import com.skydss.dataaccess.dji.media.service.IMediaService;
import com.skydss.dataaccess.dji.wayline.model.dto.WaylineJobDTO;
import com.skydss.dataaccess.dji.wayline.service.IWaylineJobService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 媒体管理
 * @version 0.2
 */
@Service
@Slf4j
public class MediaServiceImpl extends AbstractMediaService implements IMediaService {

    @Autowired
    private IFileService fileService;

    @Autowired
    private IWaylineJobService waylineJobService;

    @Autowired
    private IWebSocketMessageService webSocketMessageService;

    @Autowired
    private IDeviceRedisService deviceRedisService;

    @Autowired
    private IMediaRedisService mediaRedisService;

    @Autowired
    private DjiRedisService djiRedisService;

    @Override
    public Boolean fastUpload(String workspaceId, String fingerprint) {
        return fileService.checkExist(workspaceId, fingerprint);
    }

    @Override
    public Integer saveMediaFile(String workspaceId, MediaUploadCallbackRequest file) {
        return fileService.saveFile(workspaceId, file);
    }

    @Override
    public List<String> getAllTinyFingerprintsByWorkspaceId(String workspaceId) {
        return fileService.getAllFilesByWorkspaceId(workspaceId)
                .stream()
                .map(MediaFileDTO::getTinnyFingerprint)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getExistTinyFingerprints(String workspaceId, List<String> tinyFingerprints) {
        List<String> tinyFingerprintList = this.getAllTinyFingerprintsByWorkspaceId(workspaceId);
        return tinyFingerprints
                .stream()
                .filter(tinyFingerprintList::contains)
                .collect(Collectors.toList());

    }

    /**
     * 调整上传的文件为最高优先级
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param workspaceId 工作空间ID，用于定位作业
     * @param jobId 作业ID，指定需要设置最高优先级的作业
     */
    @Override
    public void uploadMediaHighestPriority(String workspaceId, String jobId) {
        // 根据作业ID获取作业信息，如果不存在则抛出异常
        Optional<WaylineJobDTO> jobOpt = waylineJobService.getJobByJobId(workspaceId, jobId);
        if (jobOpt.isEmpty()) {
            throw new RuntimeException(CommonErrorEnum.ILLEGAL_ARGUMENT.getMessage());
        }

        // 获取作业对应的机场SN
        String dockSn = jobOpt.get().getDockSn();
        // 构造Redis键名，用于存储最高优先级的标记
        String key = RedisConst.MEDIA_HIGHEST_PRIORITY_PREFIX + dockSn;
        // 检查Redis中是否已存在当前作业的最高优先级标记，如果存在则直接返回
        if (djiRedisService.checkExist(key) && jobId.equals(((MediaFileCountDTO) djiRedisService.get(key)).getJobId())) {
            return;
        }

        // 调用SDK接口设置媒体文件的上传优先级为最高，并处理返回结果
        TopicServicesResponse<ServicesReplyData> reply = uploadFlighttaskMediaPrioritize(
                SDKManager.getDeviceSDK(dockSn), new UploadFlighttaskMediaPrioritize().setFlightId(jobId));
        if (!reply.getData().getResult().isSuccess()) {
            throw new RuntimeException("Failed to set media job upload priority. Error: " + reply.getData().getResult());
        }
    }


    /**
     * 处理媒体文件上传结果上报事件
     * 当媒体文件上传到服务器后，设备通过MQTT协议上报上传结果此方法处理该结果
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param request 包含文件上传回调信息的请求对象
     * @param headers 消息头信息，通常包含一些元数据
     * @return 返回一个包含MQTT回复信息的响应对象，指示处理结果
     */
    @Override
    public TopicEventsResponse<MqttReply> fileUploadCallback(TopicEventsRequest<FileUploadCallback> request, MessageHeaders headers) {
        // 获取文件上传回调信息
        FileUploadCallback callback = request.getData();

        // 如果文件上传失败，记录错误日志并返回null
        if (MqttReply.CODE_SUCCESS != callback.getResult()) {
            log.error("Media file upload failed!");
            return null;
        }

        // 获取文件上传的作业ID
        String jobId = callback.getFile().getExt().getFlightId();

        // 获取当前在线设备信息和媒体文件计数信息
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(request.getGateway());
        MediaFileCountDTO mediaFileCount = mediaRedisService.getMediaCount(request.getGateway(), jobId);

        // 如果设备不在线或数据重复，则返回成功响应，不进行后续处理
        if (deviceOpt.isEmpty()
                || (Objects.nonNull(mediaFileCount) && request.getBid().equals(mediaFileCount.getBid())
                && request.getTid().equals(mediaFileCount.getTid()))) {
            return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
        }

        // 获取在线设备信息
        DeviceDTO device = deviceOpt.get();

        // 解析并保存媒体文件信息到数据库，如果保存失败，记录错误日志并返回null
        boolean isSave = parseMediaFile(callback, device);
        if (!isSave) {
            log.error("Failed to save the file to the database, please check the data manually.");
            return null;
        }

        // 更新媒体文件上传计数信息
        notifyUploadedCount(mediaFileCount, request, jobId, device);

        // 返回成功响应
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }

    /**
     * 处理媒体文件上传优先级上报的请求
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param request 包含请求数据的对象，包括飞行ID和网关信息
     * @param headers 消息头信息，未在本方法中使用
     * @return 返回一个包含MQTT回复的TopicEventsResponse对象，指示处理成功或失败
     */
    @Override
    public TopicEventsResponse<MqttReply> highestPriorityUploadFlightTaskMedia(
            TopicEventsRequest<HighestPriorityUploadFlightTaskMedia> request, MessageHeaders headers) {
        // 提取请求数据中的作业ID
        String jobId = request.getData().getFlightId();
        // 如果作业ID为空，则返回null表示处理失败
        if (!StringUtils.hasText(jobId)) {
            return null;
        }

        // 从Redis中获取当前网关的媒体文件计数信息
        MediaFileCountDTO countDTO = mediaRedisService.getMediaHighestPriority(request.getGateway());
        // 如果计数信息存在
        if (Objects.nonNull(countDTO)) {
            // 如果当前作业ID与计数信息中的作业ID相同，表示该作业已经是最高优先级
            if (jobId.equals(countDTO.getJobId())) {
                // 更新Redis中的最高优先级信息，并返回成功回复
                mediaRedisService.setMediaHighestPriority(request.getGateway(), countDTO);
                return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
            }
            // 否则，将当前作业ID设置为前一个作业ID，为后续更新做准备
            countDTO.setPreJobId(countDTO.getJobId());
        }
        // 将新的作业ID设置为当前作业ID，并更新Redis中的最高优先级信息
        countDTO.setJobId(jobId);
        mediaRedisService.setMediaHighestPriority(request.getGateway(), countDTO);

        // 尝试获取在线设备信息
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(request.getGateway());
        // 如果设备不在线，则返回null表示处理失败
        if (deviceOpt.isEmpty()) {
            return null;
        }

        // 通过WebSocket发送通知到相关工作空间中的所有Web用户
        webSocketMessageService.sendBatch(deviceOpt.get().getWorkspaceId(), UserTypeEnum.WEB.getVal(),
                BizCodeEnum.HIGHEST_PRIORITY_UPLOAD_FLIGHT_TASK_MEDIA.getCode(), countDTO);

        // 返回成功回复
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }

    /**
     * 解析媒体文件并保存相关信息
     *
     * @param callback 包含上传文件信息的回调对象
     * @param device 设备信息对象，用于获取设备序列号等信息
     * @return 返回一个布尔值，表示文件信息是否成功保存
     */
    private Boolean parseMediaFile(FileUploadCallback callback, DeviceDTO device) {
        // 将上传回调信息转换为媒体上传回调请求对象
        MediaUploadCallbackRequest file = convert2callbackRequest(callback.getFile());

        // 设置拍摄媒体的无人机序列号
        file.getExt().setSn(device.getChildDeviceSn());

        // 设置路径
        String objectKey = file.getObjectKey();
        file.setPath(objectKey.substring(Optional.of(objectKey.indexOf(OssConfiguration.objectDirPrefix))
                .filter(index -> index > 0).map(index -> index++).orElse(0),
                objectKey.lastIndexOf("/")));

        // 调用文件服务保存文件信息，返回保存结果
        return fileService.saveFile(device.getWorkspaceId(), file) > 0;
    }

    private void notifyUploadedCount(MediaFileCountDTO mediaFileCount, TopicEventsRequest<FileUploadCallback> request, String jobId, DeviceDTO dock) {
        // Do not notify when files that do not belong to the route are uploaded.
        if (Objects.isNull(mediaFileCount)) {
            return;
        }
        mediaFileCount.setBid(request.getBid());
        mediaFileCount.setTid(request.getTid());
        mediaFileCount.setUploadedCount(mediaFileCount.getUploadedCount() + 1);

        // After all the files of the job are uploaded, delete the media file key.
        if (mediaFileCount.getUploadedCount() >= mediaFileCount.getMediaCount()) {
            mediaRedisService.delMediaCount(request.getGateway(), jobId);

            // After uploading, delete the key with the highest priority.
            MediaFileCountDTO fileCount = mediaRedisService.getMediaHighestPriority(request.getGateway());
            if (Objects.nonNull(fileCount) && jobId.equals(fileCount.getJobId())) {
                mediaRedisService.delMediaHighestPriority(request.getGateway());
            }
        } else {
            mediaRedisService.setMediaCount(request.getGateway(), jobId, mediaFileCount);
        }

        webSocketMessageService.sendBatch(dock.getWorkspaceId(), UserTypeEnum.WEB.getVal(),
                BizCodeEnum.FILE_UPLOAD_CALLBACK.getCode(), mediaFileCount);
    }

    private MediaUploadCallbackRequest convert2callbackRequest(FileUploadCallbackFile file) {
        if (Objects.isNull(file)) {
            return null;
        }
        return new MediaUploadCallbackRequest()
                .setExt(Optional.ofNullable(file.getExt())
                        .map(ext -> new MediaFileExtension()
                                .setDroneModelKey(ext.getDroneModelKey())
                                .setFileGroupId(ext.getFlightId())
                                .setOriginal(ext.getOriginal())
                                .setPayloadModelKey(ext.getPayloadModelKey()))
                        .orElse(new MediaFileExtension()))
                .setMetadata(Optional.ofNullable(file.getMetadata())
                        .map(data -> new MediaFileMetadata()
                                .setAbsoluteAltitude(data.getAbsoluteAltitude())
                                .setGimbalYawDegree(data.getGimbalYawDegree())
                                .setRelativeAltitude(data.getRelativeAltitude())
                                .setShootPosition(data.getShootPosition())
                                .setCreatedTime(data.getCreatedTime()))
                        .get())
                .setName(file.getName())
                .setObjectKey(file.getObjectKey())
                .setPath(file.getPath());
    }
}
