package com.skydss.hardware.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BeBoundDeviceVo {

    @Schema(description = "唯一标识")
    private Long id;

    @Schema(description = "被绑定设备的id")
    private Long beBoundDeviceId;

    @Schema(description = "设备类型")
    private String deviceType;

    @Schema(description = "设备SN")
    private String sn;

    @Schema(description = "设备名称")
    private String name;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "型号")
    private String model;

    @Schema(description = "绑定时间")
    private LocalDateTime bindingTime;
}
