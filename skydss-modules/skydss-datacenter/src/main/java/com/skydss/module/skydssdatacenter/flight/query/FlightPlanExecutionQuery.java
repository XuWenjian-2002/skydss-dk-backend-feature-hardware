package com.skydss.module.skydssdatacenter.flight.query;

import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 飞行计划执行表查询
*
* @author YLP
* @since 2024-09-03
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行计划执行表查询")
public class FlightPlanExecutionQuery extends BaseQuery {
    @Schema
    private String aircraft;

    @Schema
    private String carrier;

    @Schema
    private String takeoffAirport;

    @Schema
    private String landAirport;

    @Schema
    private String airspaceRoute;

    @Schema
    private Integer isCarryCargo;

}