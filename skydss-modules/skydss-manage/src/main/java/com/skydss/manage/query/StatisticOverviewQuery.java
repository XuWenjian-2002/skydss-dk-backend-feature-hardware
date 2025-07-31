package com.skydss.manage.query;

import com.skydss.manage.common.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 统计概览查询
*
* @author yjh 
* @since 2024-09-19
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "统计概览查询")
public class StatisticOverviewQuery extends BaseQuery {

    private TimeRange timeRange; // 新增的时间范围枚举

    // 时间范围枚举
    public enum TimeRange {
        ONE_DAY, SEVEN_DAYS, THIRTY_DAYS
    }
}