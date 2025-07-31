package com.skydss.thirdparty.yukong.service;

import com.skydss.thirdparty.yukong.domain.request.FlightHistoryRequest;
import com.skydss.thirdparty.yukong.domain.response.*;
import com.skydss.thirdparty.yukong.domain.BoxSettings;
import reactor.core.publisher.Mono;

public interface IBoxService {
    Mono<BoxListResponse> getBoxList();
    Mono<CommonResponse> updateBoxSettings(String boxSn, BoxSettings settings);
    Mono<FlightHistoryResponse> getFlightHistory(FlightHistoryRequest request);
    Mono<CommonResponse> updateLivePushUrl(String boxSn, String pushUrl);
    Mono<CommonResponse> startLiveStream(String boxSn);
    Mono<CommonResponse> stopLiveStream(String boxSn);
    Mono<LivePullUrlResponse> getLivePullUrl(String boxSn);
    Mono<PhotoListResponse> getTaskPhotos(long taskId, int pageIndex, int pageSize);
}
