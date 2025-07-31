package com.skydss.module.skydssdatacenter.aircraft.query;


import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 航空器机型查询
*
* @author yjh 
* @since 2024-08-12
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "航空器机型查询")
public class AircraftModelQuery extends BaseQuery {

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
     * 生产厂家
     */
    @Schema(description = "生产厂家")
    private String deviceMakerName;


    /**
     * 设备类型
     */
    @Schema(description = "设备类型")
    private String typeCode;

    /**
     * 机翼类型
     */
    @Schema(description = "机翼类型")
    private String wingTypeCode;

    /**
     * 设备运行类型
     */
    @Schema(description = "设备运行类型")
    private String runTypeCode;

    /**
     * 能源类型
     */
    @Schema(description = "能源类型")
    private String energyTypeCode;


}