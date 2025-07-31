package com.skydss.thirdparty.yukong.domain.request;

import lombok.Data;

@Data
public class TemplateListRequest {
    private Integer pageIndex = 1; // 默认第一页
    private Integer pageSize = 15;  // 默认每页15条
    private String templateName;   // 航线模板名称（模糊查询）
    private String hangarId;       // 机场编号
}
