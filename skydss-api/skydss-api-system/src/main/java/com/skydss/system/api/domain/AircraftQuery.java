package com.skydss.system.api.domain;

import com.skydss.system.api.model.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
* 航空器查询
*
* @author yjh 
* @since 2024-08-12
*/
@Data
@Schema(description = "航空器查询")
public class AircraftQuery {

    @Schema(description = "当前页码")
    private Integer page; // 当前页码

    @Schema(description = "每页大小")
    private Integer size; // 每页大小

    /**
     * 产品序列号(MSN) 由各无人机生产商自行定义无人机系统的出厂编号，由多位字符组成，产品序列号要求与实名认证系统注册的一致;
     */

    @Schema(description = "产品序列号")
    private String msn;

    /**
     * 实名登记标志
     */
    @Schema(description = "实名登记标志")
    private String 	realnameRegistrationMark;

}