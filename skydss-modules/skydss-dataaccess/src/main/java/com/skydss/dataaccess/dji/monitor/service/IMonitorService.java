package com.skydss.dataaccess.dji.monitor.service;

import com.dji.sdk.cloudapi.device.DeviceDomainEnum;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;

import java.util.List;

public interface IMonitorService {

    void getFlyingList();

    List<DeviceDTO> getOnlineList(DeviceDomainEnum domain);

}
