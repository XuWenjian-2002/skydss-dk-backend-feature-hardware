package com.skydss.module.skydssdatacenter.device.query;

import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 载具表查询
*
* @author YLP
* @since 1.0.0 2024-08-29
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "载具表查询")
public class CarrierQuery extends BaseQuery {

    /**
     * 编号
     */
    @Schema(description = "编号")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;

    /**
     * 体积 单位：立方米
     */
    @Schema(description = "体积")
    private Long volume;

    /**
     * 容积 单位：立方米
     */
    @Schema(description = "容积")
    private Long capacity;

    /**
     * 自重 单位：千克（kg）
     */
    @Schema(description = "自重")
    private Long weight;

    /**
     * 载重 单位：千克（kg）
     */
    @Schema(description = "载重")
    private Long loadCapacity;


    /**
     * 是否可用 表示载具当前是否可用，0为不可用或维护中,1为可用.
     */
    @Schema(description = "是否可用")
    private Integer isEnable;

}