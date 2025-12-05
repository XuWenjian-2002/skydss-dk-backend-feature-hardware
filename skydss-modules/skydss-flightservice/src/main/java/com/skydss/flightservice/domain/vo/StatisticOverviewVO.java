package com.skydss.flightservice.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "统计总览")
public class StatisticOverviewVO {

    @Schema(description = "巡检次数")
    private Integer inspectionTimes;

    @Schema(description = "总架次")
    private Integer totalFlightSorties;

    @Schema(description = "总里程")
    private Integer totalDistance;

    @Schema(description = "总时长，单位：分钟")
    private Long totalDuration;

}
