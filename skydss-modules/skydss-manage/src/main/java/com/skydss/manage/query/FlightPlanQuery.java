package com.skydss.manage.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.skydss.manage.common.BaseQuery;

/**
* 飞行计划查询
*
* @author yjh 
* @since 2024-08-26
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行计划查询")
public class FlightPlanQuery extends BaseQuery {

    private TimeRange timeRange; // 新增的时间范围枚举

    // 时间范围枚举
    public enum TimeRange {
        ONE_DAY, SEVEN_DAYS, THIRTY_DAYS
    }

}