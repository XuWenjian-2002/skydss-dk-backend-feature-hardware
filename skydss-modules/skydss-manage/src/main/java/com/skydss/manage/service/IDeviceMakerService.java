package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.DeviceMakerQuery;
import com.skydss.manage.entity.DeviceMaker;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 设备制造商
 *
 * @author yjh 
 * @since 2024-08-12
 */
public interface IDeviceMakerService extends IService<DeviceMaker> {

    IPage<DeviceMaker> getDeviceMakersPage(DeviceMakerQuery query);

    DeviceMaker getInfoById(String id);

    int saveDeviceMaker(DeviceMaker deviceMaker);

    int updateDeviceMaker(DeviceMaker deviceMaker);
}