package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

@Data
public class UpdateTemplateDto {
    private int templateId;
    private String templateName;
    private String templateData;
    private String templateIcon;
    private String hangarId;
}
