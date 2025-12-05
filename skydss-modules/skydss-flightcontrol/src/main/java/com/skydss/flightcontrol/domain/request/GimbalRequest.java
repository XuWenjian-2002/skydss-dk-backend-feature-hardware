package com.skydss.flightcontrol.domain.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GimbalRequest {

    @NotBlank(message = "SN码不能为空")
    @Schema(description = "SN码")
    private String sn;

    @Schema(description = "上下方向 w:前；s:后；默认值空")
    private String up;

    @Schema(description = "右左方向 d:右；a:左；默认值空")
    private String right;

    @Schema(description = "右左滚动方向 e:右滚；q左滚；默认值空")
    private String roll;
}