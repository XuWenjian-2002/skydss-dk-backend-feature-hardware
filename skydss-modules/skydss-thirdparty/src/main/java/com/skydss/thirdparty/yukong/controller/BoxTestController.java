package com.skydss.thirdparty.yukong.controller;


import com.skydss.thirdparty.yukong.domain.dto.BoxDto;
import com.skydss.thirdparty.yukong.domain.response.BoxListResponse;
import com.skydss.thirdparty.yukong.service.IBoxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

@RestController
public class BoxTestController {

    @Autowired
    private IBoxService boxService;

    @GetMapping("/test/box-list")
    public ArrayList<BoxDto> testGetBoxList() {
        Mono<BoxListResponse> boxList = boxService.getBoxList();

        boxList.subscribe(response -> {
            System.out.println(response.getContent());
        });
        boxList.block();
        return boxList.block().getContent();

    }
}