package com.skydss.manage.query;

import com.skydss.manage.common.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 航线查询
*
* @author yjh 
* @since 2024-11-26
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "航线查询")
public class AirspaceLineQuery extends BaseQuery {

    /**
     * 名称
     */
    @Schema
    private String name;

    /**
     * 状态 草稿、待审批、已审批
     */
    @Schema
    private String status;

    /**
     * 航道id
     */
    @Schema
    private String airspaceRouteId;

}