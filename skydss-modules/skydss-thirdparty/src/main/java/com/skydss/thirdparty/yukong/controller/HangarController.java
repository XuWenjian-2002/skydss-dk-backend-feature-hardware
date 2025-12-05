package com.skydss.thirdparty.yukong.controller;


import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.thirdparty.yukong.service.HangarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HangarController extends BaseController {

    @Autowired
    private HangarService hangarService;

    /**
     * 获取舱外视频地址
     *
     * @param hangarId 机库编号
     * @param type 视频类型：rtmp | rtc | flv
     * @return AjaxResult 包含视频地址的通用返回结构
     */
    @GetMapping("/eapi/hangar/out-video-url")
    public AjaxResult getOutVideoUrl(
            @RequestParam String hangarId,
            @RequestParam String type) {

        try {
            // 同步调用 Service 方法
            String videoUrl = hangarService.getOutVideoUrl(hangarId, type);

            if (videoUrl != null && !videoUrl.isEmpty()) {
                return success(videoUrl);
            } else {
                return error("获取失败");
            }
        } catch (Exception e) {
            logger.error("获取舱外视频地址异常", e);
            return error("获取失败: " + e.getMessage());
        }
    }

}