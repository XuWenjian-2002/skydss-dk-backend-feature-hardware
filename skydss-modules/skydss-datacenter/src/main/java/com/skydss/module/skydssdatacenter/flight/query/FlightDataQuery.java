package com.skydss.module.skydssdatacenter.flight.query;

import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 飞行数据表查询
*
* @author YLP
* @since 2024-09-03
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行数据表查询")
public class FlightDataQuery extends BaseQuery {

    @Schema(description = "名称")
    private String flightName;

}