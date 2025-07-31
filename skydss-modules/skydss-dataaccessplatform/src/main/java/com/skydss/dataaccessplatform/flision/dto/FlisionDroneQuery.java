package com.skydss.dataaccessplatform.flision.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
* 1查询
*
* @author yjh 
* @since 2024-11-20
*/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FlisionDroneQuery {
    @Schema(description = "设备sn")
    private String sn;
    @Schema(description = "设备名称")
    private String name;
    @Schema(description = "设备类型")
    private String type;
    @Schema(description = "设备型号")
    private String modelKey;
}