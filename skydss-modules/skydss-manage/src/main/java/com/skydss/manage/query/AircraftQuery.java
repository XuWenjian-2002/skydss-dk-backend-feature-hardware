package com.skydss.manage.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.skydss.manage.common.BaseQuery;

/**
* 航空器查询
*
* @author yjh 
* @since 2024-08-12
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "航空器查询")
public class AircraftQuery extends BaseQuery {

    @Schema(description = "型号名称")
    private String modelName;

    @Schema(description = "型号id")
    private String modelId;

    /**
     * 是否启用 表示当前航空器是否启用，0为否,1为是.
     */
    @Schema
    private Integer isEnable;

    /**
     * 是否启用 表示当前航空器机型是否启用，0为否,1为是.
     */
    @Schema
    private Integer isModelEnable;
}