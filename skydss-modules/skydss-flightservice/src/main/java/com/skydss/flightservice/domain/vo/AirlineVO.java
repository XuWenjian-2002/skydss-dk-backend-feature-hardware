package com.skydss.flightservice.domain.vo;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "航线详情VO")
public class AirlineVO {
    @Schema(description = "主键")
    private Integer id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "高度模式")
    private Object heightMode;

    // 忽略该字段，不返回给前端
    @JsonIgnore
    @Schema(description = "航线元数据")
    private String metadataStr;

    @Schema(description = "航线元数据")
    private JSONObject metadata;

    @Schema(description = "高度")
    private Integer height;

    @Schema(description = "航线距离")
    private Double distance;
}