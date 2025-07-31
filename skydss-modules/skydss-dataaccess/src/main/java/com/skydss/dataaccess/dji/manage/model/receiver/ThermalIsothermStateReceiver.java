package com.skydss.dataaccess.dji.manage.model.receiver;

import com.dji.sdk.cloudapi.device.OsdDockDrone;
import com.dji.sdk.cloudapi.device.SwitchActionEnum;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Objects;

public class ThermalIsothermStateReceiver extends BasicDeviceProperty {

    private SwitchActionEnum thermalIsothermState;

    @JsonCreator
    public ThermalIsothermStateReceiver(Integer thermalIsothermState) {
        this.thermalIsothermState = SwitchActionEnum.find(thermalIsothermState);
    }

    @Override
    public boolean valid() {
        return Objects.nonNull(thermalIsothermState);
    }

    @Override
    public boolean canPublish(OsdDockDrone osd) {
        return thermalIsothermState != osd.getNightLightsState();
    }
}
