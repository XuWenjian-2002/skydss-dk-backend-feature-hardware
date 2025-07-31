package com.skydss.dataaccess.dji.firmware.model.param;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @version 1.3
 */
@Data
public class DeviceFirmwareUploadParam {

    @NotNull
    @JsonProperty("release_note")
    private String releaseNote;
    
    @NotNull
    private Boolean status;

    @NotNull
    @JsonProperty("device_name")
    private List<String> deviceName;
}
