package com.skydss.flightservice.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskExecutionPlanData {

    // TaskExecutionPlanEntity 的关键字段
    @Schema(description = "任务执行计划ID")
    private Integer taskExecutionPlanId;

    @Schema(description = "计划执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime planExecTime;

    @Schema(description = "云盒SN号")
    private String controlBoxSn;

    @Schema(description = "航线对象")
    private PlanLineData planLineData;
}