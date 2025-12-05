package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 查询执行任务详情表单
 * @author skydss
 * @since 2025-11-13
 */
@Data
@Schema(description = "查询执行任务详情表单")
public class ExecutingTaskQueryForm {

    @Schema(description = "无人机SN码（dss_drone表中的SN号）")
    @NotBlank(message = "无人机SN码不能为空")
    private String droneSn;
}

