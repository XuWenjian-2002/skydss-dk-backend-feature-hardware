package com.skydss.flightservice.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@Builder
@Schema(description = "视频VO")
public class VideoVO {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "时间戳")
    private Long timestamp;

    @Schema(description = "视频地址")
    private String videoUrl;

    @Schema(description = "视频名称")
    private String fileName;

    @Schema(description = "视频大小")
    private Long size;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "高度")
    private BigDecimal height;
}