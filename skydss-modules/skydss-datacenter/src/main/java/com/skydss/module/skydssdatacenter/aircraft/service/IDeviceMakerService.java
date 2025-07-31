package com.skydss.module.skydssdatacenter.aircraft.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.entity.DeviceMaker;
import com.skydss.module.skydssdatacenter.aircraft.query.DeviceMakerQuery;

import java.util.List;


/**
 * 设备制造商
 *
 * @author yjh 
 * @since 2024-08-12
 */
public interface IDeviceMakerService extends IService<DeviceMaker> {

    IPage<DeviceMaker> getDeviceMakersPage(DeviceMakerQuery query);

    List<DeviceMaker> getDeviceMakersList(DeviceMakerQuery query);

    DeviceMaker getInfoById(String id);

    int saveDeviceMaker(DeviceMaker deviceMaker);

    int updateDeviceMaker(DeviceMaker deviceMaker);

    String importDeviceMaker(List<DeviceMaker> list, boolean updateSupport, String operName);
}