package com.skydss.hardware.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BindDeviceForm {

    @Schema(description = "无人机ID")
    @NotNull(message = "无人机ID不能为空")
    private Integer droneId;

    @Schema(description = "绑定设备列表")
    @NotNull(message = "绑定设备列表不能为空")
    private List<BeBoundDeviceForm> beBoundDeviceFormList;

}
