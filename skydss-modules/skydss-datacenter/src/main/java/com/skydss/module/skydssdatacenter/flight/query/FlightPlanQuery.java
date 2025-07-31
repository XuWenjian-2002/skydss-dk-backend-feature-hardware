package com.skydss.module.skydssdatacenter.flight.query;

import com.baomidou.mybatisplus.annotation.TableField;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 飞行计划表查询
*
* @author YLP
* @since 2024-09-03
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行计划表查询")
public class FlightPlanQuery extends BaseQuery {

    /**
     * 计划名称
     */
    @Schema
    private String name;

    /**
     * 优先级 高/中/低
     */
    @Schema
    private String priority;

    @Schema
    private String aircraftModel;

    @Schema
    private String carrier;

    @Schema
    private String takeoffAirport;

    @Schema
    private String landAirport;

    @Schema
    private String status;


}