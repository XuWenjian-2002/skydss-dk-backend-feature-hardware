package com.skydss.flightservice.domain.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 航点动作对象
 */
@Data
public class PointAction {

    @Schema(description = "动作类型")
    private Integer type;

    @Schema(description = "参数值")
    private Float param;

    @Schema(description = "动作触发后等待时长（秒）")
    private Integer waitTime;

    @Schema(description = "喊话内容（仅在type=13/14时有效）")
    private String speakInfo;

}
