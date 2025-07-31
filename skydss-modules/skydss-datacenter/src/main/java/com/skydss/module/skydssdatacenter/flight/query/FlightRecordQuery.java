package com.skydss.module.skydssdatacenter.flight.query;

import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 飞行记录查询
*
* @author YLP
* @since 2024-09-03
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行记录查询")
public class FlightRecordQuery extends BaseQuery {

    @Schema
    private String flightPlan;

    @Schema
    private String aircraft;

    @Schema
    private Integer isCarryCargo;

    @Schema
    private String carrier;

    @Schema
    private String airspaceRoute;

    @Schema
    private Integer status;

}