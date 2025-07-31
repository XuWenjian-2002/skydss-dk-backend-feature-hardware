package com.skydss.dataaccess.dji.livestream.service.impl;

import com.dji.sdk.cloudapi.device.DeviceDomainEnum;
import com.dji.sdk.cloudapi.device.VideoId;
import com.dji.sdk.cloudapi.livestream.*;
import com.dji.sdk.cloudapi.livestream.api.AbstractLivestreamService;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.mqtt.services.ServicesReplyData;
import com.dji.sdk.mqtt.services.TopicServicesResponse;
import com.skydss.dataaccess.dji.livestream.model.dto.LiveDTO;
import com.skydss.dataaccess.dji.livestream.model.dto.LiveStreamProperty;
import com.skydss.dataaccess.dji.livestream.model.dto.LiveTypeDTO;
import com.skydss.dataaccess.dji.livestream.service.ICapacityCameraService;
import com.skydss.dataaccess.dji.livestream.service.ILiveStreamService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.param.DeviceQueryParam;
import com.skydss.dataaccess.dji.manage.service.IDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author yuejh
 * @date 2025/3/10
 */
@Service
@Transactional
public class LiveStreamServiceImpl implements ILiveStreamService {

    @Autowired
    private ICapacityCameraService capacityCameraService;

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private AbstractLivestreamService abstractLivestreamService;

    /**
     * 通过发布mqtt消息启动直播流。
     *
     * @param liveParam 需要直播参数
     * @return
     */
    @Override
    public HttpResultResponse liveStart(LiveTypeDTO liveParam) {
        // 检查这个镜头是否可用。
        HttpResultResponse<DeviceDTO> responseResult = this.checkBeforeLive(liveParam.getVideoId());
        if (HttpResultResponse.CODE_SUCCESS != responseResult.getCode()) {
            return responseResult;
        }

        // 根据直播URL类型获取相应的直播流URL。
        ILivestreamUrl url = LiveStreamProperty.get(liveParam.getUrlType());
        // 设置URL的扩展信息，如直播视频流的ID。
        url = setExt(liveParam.getUrlType(), url, liveParam.getVideoId());

        // 调用SDK方法启动直播推流。
        TopicServicesResponse<ServicesReplyData<String>> response = abstractLivestreamService.liveStartPush(
                SDKManager.getDeviceSDK(liveParam.getVideoId().getDroneSn()),
                new LiveStartPushRequest()
                        .setUrl(url)
                        .setUrlType(liveParam.getUrlType())
                        .setVideoId(liveParam.getVideoId())
                        .setVideoQuality(liveParam.getVideoQuality()));

        // 如果直播启动失败，返回错误信息。
        if (!response.getData().getResult().isSuccess()) {
            return HttpResultResponse.error(response.getData().getResult());
        }

        LiveDTO live = new LiveDTO();

        // 根据不同的URL类型，设置直播流的URL。
        switch (liveParam.getUrlType()) {
            case AGORA:
                // Agora直播类型不需要设置URL。
                break;
            case RTMP:
                // RTMP类型，将URL的协议从rtmp替换为webrtc。
                live.setUrl(url.toString().replace("rtmp", "webrtc"));
                break;
            case GB28181:
                // GB28181类型，构造特定格式的webrtc URL。
                LivestreamGb28181Url gb28181 = (LivestreamGb28181Url) url;
                live.setUrl(new StringBuilder()
                        .append("webrtc://")
                        .append(gb28181.getServerIP())
                        .append("/live/")
                        .append(gb28181.getAgentID())
                        .append("@")
                        .append(gb28181.getChannel())
                        .toString());
                break;
            case RTSP:
                // RTSP类型，直接使用响应数据中的Output字段作为URL。
                live.setUrl(response.getData().getOutput());
                break;
            case WHIP:
                // WHIP类型，将URL的协议从whip替换为whep。
                live.setUrl(url.toString().replace("whip", "whep"));
                break;
            default:
                // 如果URL类型不支持，返回错误信息。
                return HttpResultResponse.error(LiveErrorCodeEnum.URL_TYPE_NOT_SUPPORTED);
        }

        return HttpResultResponse.success(live);
    }

    /**
     * 停止直播
     * 在执行停止直播前，会进行一些必要的检查，确保直播可以被安全停止
     * 如果检查通过，则调用直播服务停止直播，并根据停止结果返回相应的响应
     * 如果直播停止失败，将返回错误响应；如果成功停止直播，将删除与设备相关的摄像头信息，并返回成功响应
     *
     * @param videoId 视频ID，用于标识和操作特定的直播视频
     * @return 返回一个包含直播停止结果的HttpResultResponse对象
     */
    @Override
    public HttpResultResponse liveStop(VideoId videoId) {
        // 执行直播前的检查，确保设备和视频信息有效
        HttpResultResponse<DeviceDTO> responseResult = this.checkBeforeLive(videoId);
        // 如果检查结果不是成功，直接返回该结果
        if (HttpResultResponse.CODE_SUCCESS != responseResult.getCode()) {
            return responseResult;
        }

        // 调用SDK方法停止直播
        TopicServicesResponse<ServicesReplyData> response = abstractLivestreamService.liveStopPush(
                SDKManager.getDeviceSDK(videoId.getDroneSn()), new LiveStopPushRequest()
                        .setVideoId(videoId));
        // 如果直播停止失败，返回错误响应
        if (!response.getData().getResult().isSuccess()) {
            return HttpResultResponse.error(response.getData().getResult());
        }
        // 直播成功停止后，删除与设备相关的摄像头信息
        capacityCameraService.deleteCapacityCameraByDeviceSn(videoId.getDroneSn());
        // 返回成功响应
        return HttpResultResponse.success();
    }

    @Override
    public HttpResultResponse liveSetQuality(LiveTypeDTO liveParam) {
        HttpResultResponse<DeviceDTO> responseResult = this.checkBeforeLive(liveParam.getVideoId());
        if (responseResult.getCode() != 0) {
            return responseResult;
        }

        TopicServicesResponse<ServicesReplyData> response = abstractLivestreamService.liveSetQuality(
                SDKManager.getDeviceSDK(responseResult.getData().getDeviceSn()), new LiveSetQualityRequest()
                        .setVideoQuality(liveParam.getVideoQuality())
                        .setVideoId(liveParam.getVideoId()));
        if (!response.getData().getResult().isSuccess()) {
            return HttpResultResponse.error(response.getData().getResult());
        }

        return HttpResultResponse.success();
    }

    @Override
    public HttpResultResponse liveLensChange(LiveTypeDTO liveParam) {
        HttpResultResponse<DeviceDTO> responseResult = this.checkBeforeLive(liveParam.getVideoId());
        if (HttpResultResponse.CODE_SUCCESS != responseResult.getCode()) {
            return responseResult;
        }

        TopicServicesResponse<ServicesReplyData> response = abstractLivestreamService.liveLensChange(
                SDKManager.getDeviceSDK(responseResult.getData().getDeviceSn()), new LiveLensChangeRequest()
                        .setVideoType(liveParam.getVideoType())
                        .setVideoId(liveParam.getVideoId()));

        if (!response.getData().getResult().isSuccess()) {
            return HttpResultResponse.error(response.getData().getResult());
        }

        return HttpResultResponse.success();
    }

    @Override
    public HttpResultResponse liveCameraChange(LiveTypeDTO liveParam) {
        HttpResultResponse<DeviceDTO> responseResult = this.checkBeforeLive(liveParam.getVideoId());
        if (HttpResultResponse.CODE_SUCCESS != responseResult.getCode()) {
            return responseResult;
        }

        TopicServicesResponse<ServicesReplyData> response = abstractLivestreamService.liveCameraChange(
                SDKManager.getDeviceSDK(responseResult.getData().getDeviceSn()), new LiveCameraChangeRequest()
                        .setCameraPosition(liveParam.getCameraPosition())
                        .setVideoId(liveParam.getVideoId()));

        if (!response.getData().getResult().isSuccess()) {
            return HttpResultResponse.error(response.getData().getResult());
        }

        return HttpResultResponse.success();
    }

    /**
     * 检查这个镜头是否可用。
     *
     * @param videoId
     * @return
     */
    private HttpResultResponse<DeviceDTO> checkBeforeLive(VideoId videoId) {

        //直播参数异常或不完整。
        if (Objects.isNull(videoId)) {
            return HttpResultResponse.error(LiveErrorCodeEnum.ERROR_PARAMETERS);
        }

        Optional<DeviceDTO> deviceOpt = deviceService.getDeviceBySn(videoId.getDroneSn());
        //检查该设备是否存在
        if (deviceOpt.isEmpty()) {
            //没有飞行器
            return HttpResultResponse.error(LiveErrorCodeEnum.NO_AIRCRAFT);
        }

        // 如果设备是DOCK，则直接返回设备信息，无需进一步检查
        if (DeviceDomainEnum.DOCK == deviceOpt.get().getDomain()) {
            return HttpResultResponse.success(deviceOpt.get());
        }

        // 如果设备不是DOCK，则根据子设备序列号查询网关设备列表
        List<DeviceDTO> gatewayList = deviceService.getDevicesByParams(
                DeviceQueryParam.builder()
                        .childSn(videoId.getDroneSn())
                        .build());
        // 检查网关设备列表是否为空
        if (gatewayList.isEmpty()) {
            //遥控器没有飞行控制权限，无法响应控制命令
            return HttpResultResponse.error(LiveErrorCodeEnum.NO_FLIGHT_CONTROL);
        }

        // 返回网关设备列表中的第一个设备信息
        return HttpResultResponse.success(gatewayList.get(0));
    }

    /**
     * 设置扩展信息到直播流URL中。
     * 这是业务自定义逻辑，仅用于测试。
     *
     * @param type    直播协议类型，决定了处理的方式。
     * @param url     原始的直播流URL对象，将根据类型进行克隆和修改。
     * @param videoId 直播视频流的ID对象。
     * @return 返回修改后的直播流URL对象。
     */
    private ILivestreamUrl setExt(UrlTypeEnum type, ILivestreamUrl url, VideoId videoId) {
        // 根据直播流URL的类型进行不同的处理。
        switch (type) {
            case AGORA:
                // 对于AGORA类型的URL，设置序列号并返回。
                LivestreamAgoraUrl agoraUrl = (LivestreamAgoraUrl) url.clone();
                return agoraUrl.setSn(videoId.getDroneSn());
            case RTMP:
                // 对于RTMP类型的URL，将序列号和负载索引附加到URL末尾。
                LivestreamRtmpUrl rtmpUrl = (LivestreamRtmpUrl) url.clone();
                return rtmpUrl.setUrl(rtmpUrl.getUrl() + videoId.getDroneSn() + "-" + videoId.getPayloadIndex().toString());
            case GB28181:
                // 对于GB28181类型的URL，生成随机数并根据设备类型设置AgentID和Channel。
                String random = String.valueOf(Math.abs(videoId.getDroneSn().hashCode()) % 1000);
                LivestreamGb28181Url gbUrl = (LivestreamGb28181Url) url.clone();
                gbUrl.setAgentID(gbUrl.getAgentID().substring(0, 20 - random.length()) + random);
                String deviceType = String.valueOf(videoId.getPayloadIndex().getType().getType());
                return gbUrl.setChannel(gbUrl.getChannel().substring(0, 20 - deviceType.length()) + deviceType);
            case WHIP:
                // 对于WHIP类型的URL，将序列号和负载索引附加到URL末尾。
                LivestreamWhipUrl whipUrl = (LivestreamWhipUrl) url.clone();
                return whipUrl.setUrl(whipUrl.getUrl() + videoId.getDroneSn() + "-" + videoId.getPayloadIndex().toString());
        }
        // 如果URL类型不匹配任何已知类型，返回原始URL。
        return url;
    }
}
