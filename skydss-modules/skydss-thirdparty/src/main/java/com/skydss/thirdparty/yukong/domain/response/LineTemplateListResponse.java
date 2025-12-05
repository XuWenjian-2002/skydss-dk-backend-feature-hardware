package com.skydss.thirdparty.yukong.domain.response;

import com.skydss.thirdparty.yukong.domain.dto.LineTemplateDto;
import lombok.Data;

@Data
public class LineTemplateListResponse {
    private Integer state;
    private String message;
    private LineTemplateDto[] content;
}