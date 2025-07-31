package com.skydss.module.skydssdatacenter.device.query;

import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 起降场查询
*
* @author YLP
* @since 1.0.0 2024-08-29
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "起降场查询")
public class AirportQuery extends BaseQuery {

    /**
     * 起降场编号
     */
    @Schema(description = "起降场编号")
    private String code;

    /**
     * 起降场名称
     */
    @Schema(description = "起降场名称")
    private String name;

    /**
     * 起降场分类
     */
    @Schema(description = "起降场分类")
    private String typeCode;

    /**
     * SN码
     */
    @Schema(description = "SN码")
    private String sn;

    /**
     * 生产厂家
     */
    @Schema(description = "生产厂家")
    private String deviceMakerId;

    /**
     * 所有人
     */
    @Schema(description = "所有人")
    private Long airportOwner;

    /**
     * 联系电话
     */
    @Schema(description = "联系电话")
    private String phone;
}

