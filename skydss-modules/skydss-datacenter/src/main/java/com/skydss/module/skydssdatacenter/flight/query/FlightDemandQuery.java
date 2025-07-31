package com.skydss.module.skydssdatacenter.flight.query;

import com.baomidou.mybatisplus.annotation.TableField;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 飞行需求表查询
*
* @author YLP
* @since 2024-09-03
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "飞行需求表查询")
public class FlightDemandQuery extends BaseQuery {

    /**
     * 需求名称
     */
    @Schema(description = "需求名称")
    private String name;

    /**
     * 需求组织
     */
    @Schema(description = "需求组织")
    private Long organizationId;

    /**
     * 需求人员
     */
    @Schema(description = "需求人员")
    private Long userId;


    /**
     * 发货地址
     */
    @Schema(description = "发货地址")
    private String shippingAddress;

    /**
     * 收货地址
     */
    @Schema(description = "收货地址")
    private String receivingAddress;

    /**
     * 需求状态 待处理、已分配、已完成、取消
     */
    @Schema(description = "需求状态 待处理、已分配、已完成、取消")
    private String status;


}