package com.skydss.manage.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.skydss.manage.common.BaseQuery;

/**
* 航空器机型查询
*
* @author yjh 
* @since 2024-08-12
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "航空器机型查询")
public class AircraftModelQuery extends BaseQuery {

    /**
     * 是否启用 表示当前航空器是否启用，0为否,1为是.
     */
    @Schema
    private Integer isEnable;
}