package com.skydss.thirdparty.yukong.domain.response;

import lombok.Data;

/**
 * 获取直播拉流地址的响应数据
 */
@Data
public class LivePullUrlResponse {
    private String rtsp; // RTSP直播地址
    private String rtmp; // RTMP直播地址
    private String flv;  // FLV直播地址
    private String rtc;  // WebRTC直播地址
}
