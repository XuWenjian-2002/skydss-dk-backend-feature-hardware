package com.skydss.module.skydssdatacenter.flight.query;

import com.baomidou.mybatisplus.annotation.TableField;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 飞行任务查询
*
* @author YLP
* @since 2024-09-03
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行任务查询")
public class FlightMissionQuery extends BaseQuery {

    /**
     * 任务名称
     */
    @Schema(description = "任务名称")
    private String name;

    /**
     * 优先级 高/中/低
     */
    @Schema(description = "优先级 高/中/低")
    private String priority;

    /**
     * 起飞起降场
     */
    @Schema(description = "起飞起降场")
    private String takeoffAirportId;

    /**
     * 降落起降场
     */
    @Schema(description = "降落起降场")
    private String landAirportId;

    /**
     * 任务状态 待审核、审核通过、已拒绝、已完成
     */
    @Schema(description = "任务状态 待审核、审核通过、已拒绝、已完成")
    private String status;
}