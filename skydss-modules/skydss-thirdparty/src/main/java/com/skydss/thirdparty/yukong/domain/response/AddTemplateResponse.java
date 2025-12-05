package com.skydss.thirdparty.yukong.domain.response;

import com.skydss.thirdparty.yukong.domain.dto.LineTemplateDto;
import lombok.Data;

@Data
public class AddTemplateResponse {
    private Integer state;
    private LineTemplateDto content;
}