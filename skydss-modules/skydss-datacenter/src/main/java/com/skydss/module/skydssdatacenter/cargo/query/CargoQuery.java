package com.skydss.module.skydssdatacenter.cargo.query;

import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
* 货物查询
*
* @author YLP
* @since 1.0.0 2024-08-28
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "货物查询")
public class CargoQuery extends BaseQuery {


    /**
     * 货物名称
     */
    @Schema(description = "货物名称")
    private String name;

    /**
     * 货物分类代码
     */
    @Schema(description = "货物分类代码")
    private String categoryCode;

    /**
     * 重量
     */
    @Schema(description = "重量")
    private Integer weight;

    /**
     * 体积
     */
    @Schema(description = "体积")
    private Integer volume;

    /**
     * 数量
     */
    @Schema(description = "数量")
    private Integer quantity;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String description;

    /**
     * 价值
     */
    @Schema(description = "价值")
    private Integer value;



}