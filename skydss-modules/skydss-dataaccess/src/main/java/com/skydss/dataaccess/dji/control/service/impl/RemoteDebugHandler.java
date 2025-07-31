package com.skydss.dataaccess.dji.control.service.impl;

import com.dji.sdk.cloudapi.device.DockModeCodeEnum;
import com.skydss.dataaccess.common.util.SpringBeanUtilsTest;
import com.skydss.dataaccess.dji.manage.service.IDeviceService;

/**
 * @author sean
 * @version 1.3
 * @date 2022/10/27
 */
public class RemoteDebugHandler {

    public boolean valid() {
        return true;
    }

    public boolean canPublish(String sn) {
        IDeviceService deviceService = SpringBeanUtilsTest.getBean(IDeviceService.class);
        DockModeCodeEnum dockMode = deviceService.getDockMode(sn);
        return DockModeCodeEnum.REMOTE_DEBUGGING == dockMode;
    }
}
