package com.skydss.module.skydssdatacenter.aircraft.query;

import com.baomidou.mybatisplus.annotation.TableField;
import com.skydss.module.skydssdatacenter.utils.BaseQuery;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 设备制造商查询
*
* @author ylp
* @since 2024-08-12
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "设备制造商查询")
public class DeviceMakerQuery extends BaseQuery {

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;

    /**
     * 类型 生产厂家类型： 0>无人机厂家 1>挂载厂家
     */
    @Schema(description = "生产厂家类型")
    private String typeCode;
    /**
     * 所在国家 生产厂家所在的国家名称。
     */
    @Schema(description = "国家")
    private String country;

    /**
     * 省份 生产厂家所在的省份或州。
     */
    @Schema(description = "省份")
    private String province;

    /**
     * 城市 生产厂家所在的城市。
     */
    @Schema(description = "城市")
    private String city;

    /**
     * 联系人 厂家的主要联系人姓名
     */
    @Schema(description = "联系人姓名")
    private String contactPerson;

    /**
     * 联系电话 厂家的联系电话。
     */
    @Schema(description = "联系电话")
    private String phone;
}