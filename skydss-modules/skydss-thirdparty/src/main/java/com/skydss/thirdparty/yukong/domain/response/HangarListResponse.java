package com.skydss.thirdparty.yukong.domain.response;

import com.skydss.thirdparty.yukong.domain.dto.BaseHangarDto;
import lombok.Data;

@Data
public class HangarListResponse {
    private Integer state;
    private String message;
    private BaseHangarDto[] content;
}