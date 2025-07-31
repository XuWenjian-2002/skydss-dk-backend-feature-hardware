package com.skydss.module.skydssactiviti.flightmanage.query;

import com.skydss.module.skydssactiviti.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 无人机操控员登记信息查询
*
* @author YLP yanliping@skydss.com
* @since 2024-10-14
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "无人机操控员登记信息查询")
public class AircraftOperatorQuery extends BaseQuery {

    /**
     * 查询条件
     */
    @Schema(description = "查询条件")
    private String searchValue;

    /**
     * 类别
     */
    @Schema(description = "类别")
    private String type;

    /**
     * 操控员执照编号
     */
    @Schema(description = "操控员执照编号")
    private String licenseNo;


    /**
     * 操控员执照种类
     */
    @Schema(description = "操控员执照种类")
    private String licenseTypeCode;

}