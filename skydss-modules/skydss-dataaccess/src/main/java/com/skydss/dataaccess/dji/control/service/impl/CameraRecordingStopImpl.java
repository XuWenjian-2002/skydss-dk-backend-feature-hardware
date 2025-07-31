package com.skydss.dataaccess.dji.control.service.impl;

import com.dji.sdk.cloudapi.device.CameraStateEnum;
import com.skydss.dataaccess.dji.control.model.param.DronePayloadParam;

/**
 * @author sean
 * @version 1.4
 * @date 2023/4/23
 */
public class CameraRecordingStopImpl extends PayloadCommandsHandler {

    public CameraRecordingStopImpl(DronePayloadParam param) {
        super(param);
    }

    @Override
    public boolean canPublish(String deviceSn) {
        super.canPublish(deviceSn);
        return CameraStateEnum.WORKING == osdCamera.getRecordingState();
    }
}
