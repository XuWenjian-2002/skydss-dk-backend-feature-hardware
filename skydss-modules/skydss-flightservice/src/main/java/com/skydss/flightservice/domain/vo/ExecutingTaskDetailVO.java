package com.skydss.flightservice.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 执行任务详情VO（包含无人机、任务、照片和视频信息）
 * @author skydss
 * @since 2025-11-13
 */
@Data
@Schema(description = "执行任务详情VO")
public class ExecutingTaskDetailVO {

    @Schema(description = "无人机信息")
    private DroneVO drone;

    @Schema(description = "任务执行计划ID")
    private Integer taskId;

    @Schema(description = "计划执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime planExecTime;

    @Schema(description = "预计执行时长，单位：min")
    private Long estimateExecDuration;

    @Schema(description = "预计结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime estimateEndTime;

    @Schema(description = "执行状态")
    private Integer status;

    @Schema(description = "执行状态描述")
    private String statusDescription;

    @Schema(description = "实际执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualExecTime;

    @Schema(description = "实际结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualEndTime;

    @Schema(description = "飞行服务名称")
    private String flightServiceTaskName;

    @Schema(description = "任务模块")
    private Integer taskModule;

    @Schema(description = "照片列表")
    private List<PhotoVO> photos;

    @Schema(description = "视频列表")
    private List<VideoVO> videos;
}

