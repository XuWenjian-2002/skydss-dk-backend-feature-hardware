package com.skydss.flightservice.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class TakeOffPoint {
    @Schema(description = "经度")
    private double lng;

    @Schema(description = "纬度")
    private double lat;

    @Schema(description = "高度（相对起飞点）")
    private float height;

}
