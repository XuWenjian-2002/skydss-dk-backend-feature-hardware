package com.skydss.dataaccess.dji.manage.model.receiver;

import com.dji.sdk.cloudapi.device.OsdDockDrone;
import com.dji.sdk.cloudapi.device.ThermalPaletteStyleEnum;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Objects;

public class ThermalCurrentPaletteStyleReceiver extends BasicDeviceProperty {

    private ThermalPaletteStyleEnum thermalCurrentPaletteStyle;

    @JsonCreator
    public ThermalCurrentPaletteStyleReceiver(Integer thermalCurrentPaletteStyle) {
        this.thermalCurrentPaletteStyle = ThermalPaletteStyleEnum.find(thermalCurrentPaletteStyle);
    }

    @Override
    public boolean valid() {
        return Objects.nonNull(thermalCurrentPaletteStyle);
    }

    @Override
    public boolean canPublish(OsdDockDrone osd) {
        //todo
        return false;
    }
}
