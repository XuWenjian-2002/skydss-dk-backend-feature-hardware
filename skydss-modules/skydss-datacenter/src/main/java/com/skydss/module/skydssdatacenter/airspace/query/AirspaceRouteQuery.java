package com.skydss.module.skydssdatacenter.airspace.query;

import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
* 空域信息_航线查询
*
* @author YLP yanliping@skydsss.com
* @since 1.0.0 2024-08-30
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "空域信息_航线查询")
public class AirspaceRouteQuery extends BaseQuery {
    private static final long serialVersionUID = 1L;

    /**
     * 起飞点
     */
    @Schema(description = "起飞点")
    private String startAirport;

    /**
     * 降落点
     */
    @Schema(description = "降落点")
    private String endAirport;

    /**
     * 航路宽度 单位千米
     */
    @Schema(description = "航路宽度")
    private BigDecimal width;

    /**
     * 航向
     */
    @Schema(description = "航向")
    private String direction;

    /**
     * 性质 物流航路、旅客航路、应急航路、伴随航路
     */
    @Schema(description = "性质")
    private String type;


}