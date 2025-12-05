package com.skydss.hardware.domain.form;

import com.skydss.hardware.domain.enums.DeviceTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BeBoundDeviceForm {

    @Schema(description = "被绑定设备的id")
//    @NotNull(message = "被绑定设备的id不能为空")
    private Integer beBoundDeviceId;

    @Schema(description = "设备类型")
    @NotNull(message = "设备类型不能为空")
    private DeviceTypeEnum deviceType;

}
