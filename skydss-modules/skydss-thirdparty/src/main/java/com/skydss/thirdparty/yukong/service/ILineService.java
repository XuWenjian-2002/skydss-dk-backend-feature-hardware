package com.skydss.thirdparty.yukong.service;

import com.skydss.thirdparty.yukong.domain.dto.UpdateTemplateDto;
import com.skydss.thirdparty.yukong.domain.request.AddTemplateRequest;
import com.skydss.thirdparty.yukong.domain.request.TemplateListRequest;
import com.skydss.thirdparty.yukong.domain.response.AddTemplateResponse;
import com.skydss.thirdparty.yukong.domain.response.CommonResponse;
import com.skydss.thirdparty.yukong.domain.response.LineTemplateListResponse;
import reactor.core.publisher.Mono;

public interface ILineService {

    Mono<String> convertKmzToProtobuf(String kmzFile);

    Mono<AddTemplateResponse> addFlightTemplate(AddTemplateRequest request);

    Mono<String> updateFlightTemplate(UpdateTemplateDto updateTemplateDto);

    Mono<String> deleteFlightTemplate(int templateId);

    Mono<LineTemplateListResponse> getFlightTemplateList(TemplateListRequest request);

    Mono<String> executeFlightTemplate(int templateId, String deviceSn, String taskOutId);

    Mono<CommonResponse> getCurrentLine(String deviceSn);
}
