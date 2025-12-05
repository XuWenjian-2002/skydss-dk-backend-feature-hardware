package com.skydss.flightservice.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "轨迹点VO")
public class TrackPointVO {

    @Schema(description = "时间戳")
    private Long timestamp;

    @Schema(description = "经度")
    private Double longitude;

    @Schema(description = "纬度")
    private Double latitude;

    @Schema(description = "海拔高度")
    private Double altitude;

    @Schema(description = "相对高度")
    private Double ultrasonic;
}