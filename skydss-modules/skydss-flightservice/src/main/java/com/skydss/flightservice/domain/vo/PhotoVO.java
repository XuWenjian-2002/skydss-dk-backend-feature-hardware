package com.skydss.flightservice.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@Builder
@Schema(description = "照片VO")
public class PhotoVO {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "时间戳")
    private Long timestamp;

    @Schema(description = "原图地址")
    private String imgUrl;

    @Schema(description = "图片名称")
    private String fileName;

    @Schema(description = "原图大小")
    private Long imgSize;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "高度")
    private BigDecimal height;
}