package com.skydss.hardware.service;

import com.skydss.hardware.domain.enums.DeviceTypeEnum;

import java.util.List;

/**
 * 设备通用服务接口
 *
 * @author yjh
 * @since 2025-08-13
 */
public interface IDeviceCommonService {

    /**
     * 校验SN码是否存在
     * @param deviceType 设备类型
     * @param sn SN码
     * @return true-不存在 false-已存在
     */
    Boolean checkSnExists(DeviceTypeEnum deviceType, String sn);

    /**
     * 获取指定设备类型的所有品牌
     * @param deviceType 设备类型
     * @return 品牌列表
     */
    List<String> getAllBrands(DeviceTypeEnum deviceType);

    /**
     * 获取指定设备类型的所有型号
     * @param deviceType 设备类型
     * @return 型号列表
     */
    List<String> getAllModels(DeviceTypeEnum deviceType);
}