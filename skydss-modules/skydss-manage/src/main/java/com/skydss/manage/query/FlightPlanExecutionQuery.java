package com.skydss.manage.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.skydss.manage.common.BaseQuery;

/**
* 飞行计划执行表查询
*
* @author yjh 
* @since 2024-09-02
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行计划执行表查询")
public class FlightPlanExecutionQuery extends BaseQuery {
}