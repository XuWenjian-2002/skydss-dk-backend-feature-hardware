package com.skydss.dataaccess.dji.livestream.model.dto;

import com.dji.sdk.cloudapi.device.VideoId;
import com.dji.sdk.cloudapi.livestream.CameraChangeVideoTypeEnum;
import com.dji.sdk.cloudapi.livestream.LensChangeVideoTypeEnum;
import com.dji.sdk.cloudapi.livestream.UrlTypeEnum;
import com.dji.sdk.cloudapi.livestream.VideoQualityEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 接收直播参数的DTO类.
 * 该类用于定义直播的相关参数，包括直播协议类型、直播视频流的ID、直播质量和视频类型.
 * {
 *   "video_id":"1ZNDH1D0010098/42-0-0/zoom-0",
 *   "url_type": 1,
 *   "video_quality": 1,
 *   "video_type": "zoom",
 *   "camera_position": 0
 * }
 * @author yuejh
 * @date 2025/3/10
 */
@Data
@Schema(description = "直播参数")
public class LiveTypeDTO {

    /**
     * 直播协议类型.
     * {"0":"声网 Agora","1":"RTMP","3":"GB28181","4":"WebRTC"}
     * WebRTC 只支持 WHIP 协议的信令交互
     */
    @JsonProperty("url_type")//用于在 Java 对象和 JSON 数据之间进行序列化和反序列化时，指定字段的名称。
    @Schema(description = "直播协议类型")
    private UrlTypeEnum urlType;

    /**
     * 直播视频流的 ID.
     * 某路在推视频码流的标识符，格式为 {sn}/{camera_index}/{video_index}。
     * 其中 {sn} 为视频源设备序列号。{camera_index} 为相机索引，使用 {type-subtype-gimbalindex} 的格式。{video_index} 为该相机级别的视频源可以选择的码流索引。
     */
    @JsonProperty("video_id")
    @Schema(description = "直播视频流的ID")
    private VideoId videoId;

    /**
     * 直播质量.
     * {"0":"自适应","1":"流畅","2":"标清","3":"高清","4":"超清"}
     * 不同清晰度的分辨率与码率分别为，流畅：960 * 540、1Mbps，标清：1280 * 720、1Mbps，高清：1280 * 720、1.5Mbps，超清：1920 * 1080、8Mbps
     */
    @JsonProperty("video_quality")
    @Schema(description = "直播质量")
    private VideoQualityEnum videoQuality;

    /**
     * 视频类型枚举类，用于表示直播流的镜头类型
     * 提供了三种镜头类型：变焦(zoom)、广角(wide)和红外(ir)
     */
    @JsonProperty("video_type")
    @Schema(description = "直播视频流镜头类型")
    private LensChangeVideoTypeEnum videoType;

    /**
     * 相机位置枚举类，用于表示直播流的机场的相机
     * 提供了两个相机：舱内(0)、舱外(1)
     */
    @JsonProperty("camera_position")
    @Schema(description = "FPV 位置")
    private CameraChangeVideoTypeEnum cameraPosition;

}
