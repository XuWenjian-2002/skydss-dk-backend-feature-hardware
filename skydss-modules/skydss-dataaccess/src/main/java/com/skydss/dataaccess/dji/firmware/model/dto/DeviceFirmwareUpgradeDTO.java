package com.skydss.dataaccess.dji.firmware.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @version 1.2
 */
@Data
public class DeviceFirmwareUpgradeDTO {

    @JsonProperty("deviceName")
    private String deviceName;

    @JsonProperty("sn")
    private String sn;

    @JsonProperty("productVersion")
    private String productVersion;

    @JsonProperty("firmwareUpgradeType")
    private Integer firmwareUpgradeType;
}
