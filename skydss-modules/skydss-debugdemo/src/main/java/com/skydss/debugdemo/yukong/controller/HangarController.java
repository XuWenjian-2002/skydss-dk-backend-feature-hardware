package com.skydss.debugdemo.yukong.controller;

import com.skydss.debugdemo.yukong.domain.response.CommonResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HangarController {

    /**
     * 获取舱外视频地址（模拟）
     *
     * @param hangarId 机库编号
     * @param type 视频类型：rtmp | rtc | flv
     * @return 返回包含视频地址的通用响应对象
     */
    @GetMapping("/eapi/video/out/{hangarId}/{type}")
    public CommonResponse<String> getOutVideoUrl(@PathVariable String hangarId, @PathVariable String type) {
        // 参数校验
        if (hangarId == null || hangarId.isEmpty()) {
            throw new IllegalArgumentException("hangarId cannot be empty");
        }
        if (!"rtmp".equals(type) && !"rtc".equals(type) && !"flv".equals(type)) {
            throw new IllegalArgumentException("type must be one of: rtmp, rtc, flv");
        }

        // 构造模拟返回的视频地址
        String videoUrl = String.format("rtmp://mock-video-server/%s/stream.%s", hangarId, type);

        // 构造通用响应
        CommonResponse<String> response = new CommonResponse<>();
        response.setState(0); // 模拟成功状态码
        response.setContent(videoUrl);

        return response;
    }

}
