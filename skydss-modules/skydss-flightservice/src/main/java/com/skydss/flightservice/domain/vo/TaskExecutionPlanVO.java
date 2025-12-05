package com.skydss.flightservice.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "任务执行计划VO")
public class TaskExecutionPlanVO {

    // TaskExecutionPlanEntity 的关键字段
    @Schema(description = "任务执行计划ID")
    private Integer id;

    @Schema(description = "计划执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime planExecTime;

    @Schema(description = "预计执行时长，单位：min")
    private Long estimateExecDuration;

    @Schema(description = "预计结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime estimateEndTime;

    @Schema(description = "执行状态")
    private Integer status;

    @Schema(description = "执行状态描述")
    private String statusDescription;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @Schema(description = "实际执行时间")
    private LocalDateTime actualExecTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @Schema(description = "实际结束时间")
    private LocalDateTime actualEndTime;

    @Schema(description = "未执行原因")
    private String nonExecReason;

    // FlightServiceTaskEntity 的关键字段
    @Schema(description = "飞行服务ID")
    private Integer flightServiceTaskId;

    @Schema(description = "飞行服务名称")
    private String flightServiceTaskName;

    @Schema(description = "任务模块")
    private Integer taskModule;

    @Schema(description = "模板id")
    private Integer tempId;

    @Schema(description = "航线id")
    private Integer airlineId;

    @Schema(description = "航线名称")
    private String airlineName;

    @Schema(description = "航线距离")
    private Integer airlineDistance;

    @Schema(description = "无人机id")
    private Integer droneId;

    @Schema(description = "无人机名称")
    private String droneName;

    @Schema(description = "审批状态")
    private Integer approveStatus;
}