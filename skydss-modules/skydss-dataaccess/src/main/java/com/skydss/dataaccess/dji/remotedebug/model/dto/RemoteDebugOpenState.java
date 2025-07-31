package com.skydss.dataaccess.dji.remotedebug.model.dto;

import com.dji.sdk.cloudapi.device.DockModeCodeEnum;
import com.skydss.dataaccess.common.util.SpringBeanUtilsTest;
import com.skydss.dataaccess.dji.control.service.impl.RemoteDebugHandler;
import com.skydss.dataaccess.dji.manage.service.IDeviceService;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @version 1.4
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RemoteDebugOpenState extends RemoteDebugHandler {

    @Override
    /**
     * 检查设备是否可以发布
     * <p>
     * 根据设备的序列号获取设备当前的模式，仅当设备处于空闲状态时允许发布
     *
     * @param sn 设备序列号，用于唯一标识一个设备
     * @return 如果设备可以发布，则返回true；否则返回false
     */
    public boolean canPublish(String sn) {
        // 获取IDeviceService实例，用于后续调用获取设备模式方法
        IDeviceService deviceService = SpringBeanUtilsTest.getBean(IDeviceService.class);

        // 调用getDockMode方法获取设备当前的模式
        DockModeCodeEnum dockMode = deviceService.getDockMode(sn);

        // 判断设备模式是否为IDLE（空闲），如果是，则返回true，表示可以发布；否则返回false，表示不可以发布
        return DockModeCodeEnum.IDLE == dockMode;
    }
}
