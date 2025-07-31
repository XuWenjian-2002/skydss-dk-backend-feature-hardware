package com.skydss.manage.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.skydss.manage.common.BaseQuery;

/**
* 飞行任务查询
*
* @author yjh 
* @since 2024-08-19
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行任务查询")
public class FlightMissionQuery extends BaseQuery {
}