package com.skydss.dataaccess.dji.manage.model.receiver;

import com.dji.sdk.cloudapi.device.OsdDockDrone;
import com.dji.sdk.cloudapi.device.ThermalGainModeEnum;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Objects;

public class ThermalGainModeReceiver extends BasicDeviceProperty {

    private ThermalGainModeEnum thermalGainModeEnum;

    @JsonCreator
    public ThermalGainModeReceiver(Integer thermalGainModeEnum) {
        this.thermalGainModeEnum = ThermalGainModeEnum.find(thermalGainModeEnum);
    }

    @Override
    public boolean valid() {
        return Objects.nonNull(thermalGainModeEnum);
    }

    @Override
    public boolean canPublish(OsdDockDrone osd) {
        //todo
        return false;
    }
}
