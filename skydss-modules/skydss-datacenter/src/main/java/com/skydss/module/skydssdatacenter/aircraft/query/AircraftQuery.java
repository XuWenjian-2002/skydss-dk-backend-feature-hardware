package com.skydss.module.skydssdatacenter.aircraft.query;

import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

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

    @Schema(description = "机型")
    private String modelName;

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
     * 机号
     */
    @Schema(description = "机号")
    private String number;

    /**
     * 北斗号
     */
    @Schema(description = "北斗号")
    private String beidou;

    /**
     * 产品序列号(MSN) 由各无人机生产商自行定义无人机系统的出厂编号，由多位字符组成，产品序列号要求与实名认证系统注册的一致;
     */

    @Schema(description = "产品序列号")
    private String msn;

    /**
     * 操控员
     */
    @Schema(description = "操控员")
    private String operatorId;



    /**
     * 实名登记标志
     */
    @Schema(description = "实名登记标志")
    private String 	realnameRegistrationMark;

}