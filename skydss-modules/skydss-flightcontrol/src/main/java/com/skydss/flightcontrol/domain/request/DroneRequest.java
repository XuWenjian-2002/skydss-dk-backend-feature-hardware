package com.skydss.flightcontrol.domain.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DroneRequest {

    @NotBlank(message = "SN码不能为空")
    @Schema(description = "SN码")
    private String sn;

    @Schema(description = "档位 1 ~ 5；默认值0")
    private Integer gear;

    @Schema(description = "前后方向 w:前；s:后；默认值空")
    private String front;

    @Schema(description = "左右方向 a:左；d:右；默认值空")
    private String right;

    @Schema(description = "上下方向 c:上；z:下；默认值空")
    private String up;

    @Schema(description = "q:左；e:右；默认值空")
    private String yaw;
}