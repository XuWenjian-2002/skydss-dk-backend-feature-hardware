package com.skydss.hardware.domain.form;

import com.skydss.hardware.domain.enums.DeviceTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * SN码校验请求参数
 *
 * @author yjh
 * @since 2025-08-13
 */
@Data
@Schema(description = "SN码校验请求参数")
public class SnCheckForm {

    @Schema(description = "设备类型（枚举值：DOCK/BOX/PAYLOAD/DRONE/OTHER）", required = true)
    @NotNull(message = "设备类型不能为空")
    private DeviceTypeEnum deviceType;

    @Schema(description = "SN码", required = true)
    @NotBlank(message = "SN码不能为空")
    private String sn;
}