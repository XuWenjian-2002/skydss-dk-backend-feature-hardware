package com.skydss.dataaccess.dji.livestream.service;

import com.dji.sdk.cloudapi.device.VideoId;
import com.dji.sdk.common.HttpResultResponse;
import com.skydss.dataaccess.dji.livestream.model.dto.LiveTypeDTO;

/**
 * @author yuejh
 * @date 2025/3/10
 */
public interface ILiveStreamService {

    /**
     * 通过发布mqtt消息启动直播流。
     * @param liveParam 需要直播参数
     * @return
     */
    HttpResultResponse liveStart(LiveTypeDTO liveParam);

    /**
     * 通过发布mqtt消息停止直播流。
     * @param videoId
     * @return
     */
    HttpResultResponse liveStop(VideoId videoId);

    /**
     * 通过发布mqtt消息重新调整直播流的清晰度。
     * @param liveParam
     * @return
     */
    HttpResultResponse liveSetQuality(LiveTypeDTO liveParam);

    /**
     * 在直播期间切换设备的镜头。
     * @param liveParam
     * @return
     */
    HttpResultResponse liveLensChange(LiveTypeDTO liveParam);


    HttpResultResponse liveCameraChange(LiveTypeDTO liveParam);
}
