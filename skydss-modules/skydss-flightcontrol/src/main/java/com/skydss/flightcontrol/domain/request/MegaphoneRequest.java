package com.skydss.flightcontrol.domain.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MegaphoneRequest {

    @Schema(description = "SN码")
    @NotBlank(message = "SN码不能为空")
    private String sn;

    @Schema(description = "文字")
    @NotBlank(message = "喊话内容不能为空")
    private String text;

}