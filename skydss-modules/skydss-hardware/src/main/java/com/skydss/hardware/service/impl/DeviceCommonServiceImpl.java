package com.skydss.hardware.service.impl;

import com.skydss.hardware.domain.enums.DeviceTypeEnum;
import com.skydss.hardware.service.IDeviceCommonService;
import com.skydss.hardware.service.IDroneService;
import com.skydss.hardware.service.IOtherService;
import com.skydss.hardware.service.IPayloadService;
import com.skydss.hardware.service.IControlBoxService;
import com.skydss.hardware.service.IDockService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 设备通用服务实现类
 *
 * @author yjh
 * @since 2025-08-13
 */
@Service
@RequiredArgsConstructor
public class DeviceCommonServiceImpl implements IDeviceCommonService {

    @Autowired
    private IDockService dockService;

    @Autowired
    private IControlBoxService controlBoxService;

    @Autowired
    private IDroneService droneService;

    @Autowired
    private IOtherService otherService;

    @Autowired
    private IPayloadService payloadService;

    @Override
    public Boolean checkSnExists(DeviceTypeEnum deviceType, String sn) {
        switch (deviceType) {
            case DOCK:
                return !dockService.checkSn(sn);
            case BOX:
                return !controlBoxService.checkSn(sn);
            case DRONE:
                return !droneService.checkSn(sn);
            case OTHER:
                return !otherService.checkSn(sn);
            case PAYLOAD:
                return !payloadService.checkSn(sn);
            default:
                throw new IllegalArgumentException("不支持的设备类型: " + deviceType);
        }
    }

    @Override
    public List<String> getAllBrands(DeviceTypeEnum deviceType) {
        switch (deviceType) {
            case DOCK:
                return dockService.getAllBrands();
            case BOX:
                return controlBoxService.getAllBrands();
            case DRONE:
                return droneService.getAllBrands();
            case OTHER:
                return otherService.getAllBrands();
            case PAYLOAD:
                return payloadService.getAllBrands();
            default:
                throw new IllegalArgumentException("不支持的设备类型: " + deviceType);
        }
    }

    @Override
    public List<String> getAllModels(DeviceTypeEnum deviceType) {
        switch (deviceType) {
            case DOCK:
                return dockService.getAllModels();
            case BOX:
                return controlBoxService.getAllModels();
            case DRONE:
                return droneService.getAllModels();
            case OTHER:
                return otherService.getAllModels();
            case PAYLOAD:
                return payloadService.getAllModels();
            default:
                throw new IllegalArgumentException("不支持的设备类型: " + deviceType);
        }
    }
}