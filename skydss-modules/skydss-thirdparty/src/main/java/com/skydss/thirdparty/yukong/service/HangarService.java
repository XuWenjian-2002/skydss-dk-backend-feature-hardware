package com.skydss.thirdparty.yukong.service;

import com.skydss.thirdparty.yukong.domain.model.PlanLineData;
import com.skydss.thirdparty.yukong.domain.request.DjiDroneControlRequest;
import com.skydss.thirdparty.yukong.domain.request.UpdateHangarRequest;
import com.skydss.thirdparty.yukong.domain.response.CommonResponse;
import com.skydss.thirdparty.yukong.domain.response.HangarListResponse;
import reactor.core.publisher.Mono;

public interface HangarService {
    Mono<HangarListResponse> getHangarList();

    Mono<CommonResponse> sendHangarCommand(String hangarId, Integer instructId);

    Mono<CommonResponse> planHangarLine(PlanLineData planLineData, String taskOutId);

    Mono<CommonResponse> updateHangarInfo(UpdateHangarRequest request);

    String getOutVideoUrl(String hangarId, String type);

    String getInVideoUrl(String hangarId, String type);

    Mono<CommonResponse> controlHangarLine(String deviceSn, Integer actionId);

    Mono<String> getDroneVideoUrl(String hangarId, String type);

    Mono<CommonResponse> sendDjiDroneCommand(DjiDroneControlRequest request);
}