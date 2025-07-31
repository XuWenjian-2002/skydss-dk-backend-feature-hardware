package com.skydss.dataaccess.dji.livestream.controller;

import com.dji.sdk.common.HttpResultResponse;
import com.skydss.dataaccess.dji.livestream.model.dto.CapacityCameraDTO;
import com.skydss.dataaccess.dji.livestream.model.dto.LiveTypeDTO;
import com.skydss.dataaccess.dji.livestream.service.ICapacityCameraService;
import com.skydss.dataaccess.dji.livestream.service.ILiveStreamService;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 直播功能接口 前端控制器
 * 适用于 DJI RC Pro 行业版、DJI RC Plus 2 行业版、DJI Dock、DJI Dock 2、DJI Dock 3
 * @author yuejh
 * @date 2025/3/10
 */
@Schema(description = "直播功能接口")
@RestController
@Slf4j
@RequestMapping("dji/live")
public class LiveStreamController {

    @Autowired
    private ILiveStreamService liveStreamService;

    @Autowired
    private ICapacityCameraService capacityCameraService;

    /**
     * 根据设备序列号查询该设备可直播的所有摄像头数据。
     * @param sn
     * @return live capability
     */
    @GetMapping("/capacity")
    public HttpResultResponse<List<CapacityCameraDTO>> getLiveCapacity(String sn) {

        List<CapacityCameraDTO> liveCapacity = capacityCameraService.getCapacityCameraByDeviceSn(sn);

        return HttpResultResponse.success(liveCapacity);
    }

    /**
     * 开始直播
     *
     * @param liveParam 直播参数。
     * @return
     */
    @Schema(description = "开始直播")
    @PostMapping("/streams/start")
    public HttpResultResponse liveStart(@RequestBody LiveTypeDTO liveParam) {
        return liveStreamService.liveStart(liveParam);
    }

    /**
     * 停止直播
     * @param liveParam 直播参数。
     * @return
     */
    @Schema(description = "停止直播")
    @PostMapping("/streams/stop")
    public HttpResultResponse liveStop(@RequestBody LiveTypeDTO liveParam) {
        return liveStreamService.liveStop(liveParam.getVideoId());
    }

    /**
     * 设置直播清晰度
     * @param liveParam 直播参数。
     * @return
     */
    @Schema(description = "设置直播清晰度")
    @PostMapping("/streams/set-quality")
    public HttpResultResponse liveSetQuality(@RequestBody LiveTypeDTO liveParam) {
        return liveStreamService.liveSetQuality(liveParam);
    }

    /**
     * 设置直播镜头
     * @param liveParam 直播参数。
     * @return
     */
    @Schema(description = "设置直播镜头")
    @PostMapping("/streams/lens-change")
    public HttpResultResponse liveLensChange(@RequestBody LiveTypeDTO liveParam) {
        return liveStreamService.liveLensChange(liveParam);
    }

    /**
     * 直播相机切换
     * @param liveParam 直播参数。
     * @return
     */
    @Schema(description = "直播相机切换")
    @PostMapping("/streams/camera-change")
    public HttpResultResponse liveCameraChange(@RequestBody LiveTypeDTO liveParam) {
        return liveStreamService.liveCameraChange(liveParam);
    }

}
