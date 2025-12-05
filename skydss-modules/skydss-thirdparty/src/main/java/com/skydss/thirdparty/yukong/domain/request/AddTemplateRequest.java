package com.skydss.thirdparty.yukong.domain.request;

import lombok.Data;

@Data
public class AddTemplateRequest {
    private String templateName;
    private String templateData;
    private String templateIcon;
    private String hangarId;

    public AddTemplateRequest(String templateName, String templateData, String templateIcon, String hangarId) {
        this.templateName = templateName;
        this.templateData = templateData;
        this.templateIcon = templateIcon;
        this.hangarId = hangarId;
    }
}
