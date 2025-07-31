package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class FlightServicePublishForm extends AirlineTimeForm {

    @Schema(description = "名称")
    @NotBlank(message = "名称不能为空")
    private String name;

    @Schema(description = "任务模块")
    @NotNull(message = "任务模块不能为空")
    private Integer taskModule;

    @Schema(description = "模板id")
    private Integer tempId;

    @Schema(description = "无人机id")
    @NotNull(message = "无人机id不能为空")
    private Integer droneId;

    @Schema(description = "监督员id")
    private Integer supervisorId;

    @Schema(description = "航点数据")
    private List<TaskAirlinePoint> points;

    /**
     * 单位：分钟
     */
    @Schema(hidden = true)
    private Long droneRoundTripTime;

    @Schema(hidden = true)
    private List<LocalDateTime> multiFrequencyAllTimePoints;

}
