package com.skydss.dataaccess.dji.manage.model.receiver;

import com.dji.sdk.cloudapi.device.ExitWaylineWhenRcLostEnum;
import com.dji.sdk.cloudapi.device.OsdDockDrone;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Objects;

public class ExitWaylineWhenRcLostReceiver extends BasicDeviceProperty  {

    private ExitWaylineWhenRcLostEnum exitWaylineWhenRcLostEnum;

    @JsonCreator
    public ExitWaylineWhenRcLostReceiver(Integer exitWaylineWhenRcLostEnum) {
        this.exitWaylineWhenRcLostEnum = ExitWaylineWhenRcLostEnum.find(exitWaylineWhenRcLostEnum);
    }

    @Override
    public boolean valid() {
        return Objects.nonNull(exitWaylineWhenRcLostEnum);
    }

    @Override
    public boolean canPublish(OsdDockDrone osd) {
        return exitWaylineWhenRcLostEnum != osd.getExitWaylineWhenRcLost();
    }
}
