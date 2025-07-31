package com.skydss.debugdemo.yukong.controller;

import com.skydss.debugdemo.yukong.BoxListItem;
import com.skydss.debugdemo.yukong.BoxListResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Arrays;

@RestController
@RequestMapping("/eapi/box")
public class BoxController {
    @GetMapping("/list")
    public Mono<BoxListResponse> getBoxList() {
        // 构造模拟数据
        BoxListItem item1 = new BoxListItem();
        item1.setBoxSn("M31220230425010");
        item1.setBoxName("M31220230425010");
        item1.setBoxVersion("DKM_0.4.4");
        item1.setStartTime("2023-09-15 16:56:46");

        item1.setOnLine(1);
        item1.setVideoServer("118.178.106.75");
        item1.setVideoPort(17047);
        item1.setLastTaskId(274);

        BoxListItem item2 = new BoxListItem();
        item2.setBoxSn("M24220220908033");
        item2.setBoxName("M24220220908033");
        item2.setBoxVersion("DKM_0.4.4");
        item2.setStartTime("2023-09-14 19:31:32");
        item2.setOnLine(0);
        item2.setVideoServer("--");
        item2.setVideoPort(0);
        item2.setLastTaskId(269);

        BoxListResponse response = new BoxListResponse();
        response.setState(0);
        response.setContent(Arrays.asList(item1, item2));

        return Mono.just(response);
    }
}
