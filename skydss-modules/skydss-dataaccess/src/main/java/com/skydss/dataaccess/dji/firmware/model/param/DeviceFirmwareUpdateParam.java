package com.skydss.dataaccess.dji.firmware.model.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @version 1.3
 */
@Data
public class DeviceFirmwareUpdateParam {

    @NotNull
    private Boolean status;
}
