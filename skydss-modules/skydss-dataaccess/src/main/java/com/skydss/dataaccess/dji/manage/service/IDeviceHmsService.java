package com.skydss.dataaccess.dji.manage.service;

import com.dji.sdk.common.PaginationData;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceHmsDTO;
import com.skydss.dataaccess.dji.manage.model.param.DeviceHmsQueryParam;

/**
 * @author sean
 * @version 1.1
 * @date 2022/7/6
 */
public interface IDeviceHmsService {

    /**
     * 根据查询参数分页查询hms数据。
     * @param param
     * @return
     */
    PaginationData<DeviceHmsDTO> getDeviceHmsByParam(DeviceHmsQueryParam param);

    /**
     * 更新设备的未读消息状态
     * @param deviceSn
     */
    void updateUnreadHms(String deviceSn);
}
