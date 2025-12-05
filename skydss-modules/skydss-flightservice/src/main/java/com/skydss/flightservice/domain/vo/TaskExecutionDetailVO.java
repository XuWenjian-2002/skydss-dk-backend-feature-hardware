package com.skydss.flightservice.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "历史任务详情VO")
public class TaskExecutionDetailVO {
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

    @Schema(description = "任务状态")
    private Integer status;

    @Schema(description = "执行状态描述")
    private String statusDescription;

    @Schema(description = "实际执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualExecTime;

    @Schema(description = "实际结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualEndTime;

    @Schema(description = "飞行时长（单位：分钟）")
    private Long flightDuration;

    @Schema(description = "未执行原因")
    private String nonExecReason;

    @Schema(description = "飞行服务ID")
    private Integer flightServiceTaskId;

    @Schema(description = "飞行服务名称")
    private String flightServiceTaskName;

    @Schema(description = "任务模块")
    private Integer taskModule;

    @Schema(description = "模板id")
    private Integer tempId;

    @Schema(description = "航线信息")
    private AirlineVO airline;

    @Schema(description = "无人机信息")
    private DroneVO drone;

    @Schema(description = "控制盒SN")
    private String controlBoxSn;

    @Schema(description = "轨迹点数据")
    private List<TrackPointVO> trackPoints;

    @Schema(description = "照片列表")
    private List<PhotoVO> photos;

    @Schema(description = "视频列表")
    private List<VideoVO> videos;
}