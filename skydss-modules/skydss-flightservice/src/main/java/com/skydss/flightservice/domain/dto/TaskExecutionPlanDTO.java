package com.skydss.flightservice.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.flightservice.domain.entity.TaskAirlinePointEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TaskExecutionPlanDTO {

    @Schema(description = "任务执行计划ID")
    private Integer id;

    @Schema(description = "计划执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime planExecTime;

    // FlightServiceTaskEntity 的关键字段
    @Schema(description = "飞行服务ID")
    private Integer flightServiceTaskId;

    @Schema(description = "飞行服务名称")
    private String flightServiceTaskName;

    @Schema(description = "航线id")
    private Integer airlineId;

    @Schema(description = "航线名称")
    private String airlineName;

    @Schema(description = "航线元数据")
    private String airlineMetadata;

    @Schema(description = "无人机id")
    private Integer droneId;

    @Schema(description = "无人机名称")
    private String droneName;

    @Schema(description = "云盒SN号")
    private String controlBoxSn;

    @Schema(description = "任务航点列表")
    private List<TaskAirlinePointEntity> taskAirlinePoints;

    @Schema(description = "经度")
    private double lng;

    @Schema(description = "纬度")
    private double lat;

    @Schema(description = "高度")
    private float height;

}
