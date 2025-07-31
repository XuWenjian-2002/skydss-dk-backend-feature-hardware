package com.skydss.thirdparty.yukong.domain.request;

import lombok.Data;

@Data
public class PlanLineRequest {
    private String lineData; // Base64 编码后的航线数据
    private String taskOutId; // 第三方任务编号（可选）

    public PlanLineRequest(String lineData, String taskOutId) {
        this.lineData = lineData;
        this.taskOutId = taskOutId;
    }
}
