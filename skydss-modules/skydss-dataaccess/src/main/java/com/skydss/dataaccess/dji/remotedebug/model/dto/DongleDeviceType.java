package com.skydss.dataaccess.dji.remotedebug.model.dto;

import com.dji.sdk.cloudapi.debug.DongleDeviceTypeEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import com.skydss.dataaccess.dji.control.service.impl.RemoteDebugHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @version 1.3
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor

public class DongleDeviceType extends RemoteDebugHandler {

    private DongleDeviceTypeEnum dongleDeviceType;

    @JsonCreator
    public DongleDeviceType(@JsonProperty("action") Integer dongleDeviceType) {
        if (dongleDeviceType == 0) {
            this.dongleDeviceType = DongleDeviceTypeEnum.DOCK;
        } else if (dongleDeviceType == 1) {
            this.dongleDeviceType = DongleDeviceTypeEnum.DRONE;
        } else {
            throw new IllegalArgumentException("Invalid dongle device type: " + dongleDeviceType);
        }
    }

    @JsonValue
    public Map toMap() {
        return Map.of("device_type", dongleDeviceType.getType());
    }
}
