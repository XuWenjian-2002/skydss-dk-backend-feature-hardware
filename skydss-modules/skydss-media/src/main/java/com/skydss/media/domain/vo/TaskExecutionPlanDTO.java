package com.skydss.media.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "历史任务详情VO")
public class TaskExecutionPlanDTO {
    @Schema(description = "任务执行计划ID")
    private Integer id;

    @Schema(description = "计划开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime planExecTime;

    @Schema(description = "预计结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime estimateEndTime;

    @Schema(description = "预计执行时长")
    private Integer estimateExecDuration;

    @Schema(description = "实际执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualExecTime;

    @Schema(description = "实际结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualEndTime;

    @Schema(description = "飞行服务ID")
    private Integer flightServiceTaskId;

    @Schema(description = "飞行服务名称")
    private String flightServiceTaskName;

    @Schema(description = "任务模块")
    private Integer taskModule;

    @Schema(description = "任务状态")
    private Integer status;

}