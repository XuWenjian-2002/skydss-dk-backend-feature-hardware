package com.skydss.hardware.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class DroneWithBindDeviceVo{

    @Schema(description = "唯一标识")
    private Integer droneId;

    @Schema(description = "SN号")
    private String sn;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "被绑定的云盒列表")
    private BeBoundDeviceVo beBoundControlBox;

    @Schema(description = "被绑定的机场列表")
    private BeBoundDeviceVo beBoundDock;

    @Schema(description = "被绑定的挂载设备列表")
    private List<BeBoundDeviceVo> beBoundPayloadList;

}
