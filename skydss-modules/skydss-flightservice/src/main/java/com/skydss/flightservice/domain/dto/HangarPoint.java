package com.skydss.flightservice.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 机库航点信息（起飞或降落点）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "机库航点信息（起飞或降落点）")
public class HangarPoint {

    @Schema(description = "机库编号")
    private String hangarId;

    @Schema(description = "机场经度")
    private double hangarLng;

    @Schema(description = "机场纬度")
    private double hangarLat;

    @Schema(description = "备降点经度")
    private double alternateLng;

    @Schema(description = "备降点纬度")
    private double alternateLat;

    @Schema(description = "媒体上传标志")
    private int mediaUploadFlag;
}
