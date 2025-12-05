package com.skydss.flightservice.domain.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.flightservice.domain.dto.PlanLineData;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class DroneAirlineChangeRequest {

    @Schema(description = "云盒SN号")
    private String sn;

    @Schema(description = "任务执行计划ID")
    private Integer taskExecutionPlanId;

    @Schema(description = "计划执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:00")
    private LocalDateTime planExecTime;

    @Schema(description = "航线对象")
    private PlanLineData planLineData;
}
