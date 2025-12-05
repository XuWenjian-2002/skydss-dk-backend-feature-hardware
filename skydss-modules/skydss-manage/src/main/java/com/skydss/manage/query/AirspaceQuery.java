package com.skydss.manage.query;

import com.skydss.manage.common.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 空域信息查询
*
* @author yjh 
* @since 2024-09-18
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "空域信息查询")
public class AirspaceQuery extends BaseQuery {
    /**
     * 空域类型
     */
    @Schema
    private String airspaceTypeCode;

    /**
     * 是否启用 表示当前空域是否启用，0为否,1为是.
     */
    @Schema
    private Integer isEnable;
}