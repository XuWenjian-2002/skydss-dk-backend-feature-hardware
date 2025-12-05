package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.AircraftModelQuery;
import com.skydss.manage.entity.AircraftModel;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 航空器机型
 *
 * @author yjh 
 * @since 2024-08-12
 */
public interface IAircraftModelService extends IService<AircraftModel> {

    IPage<AircraftModel> getAircraftModelsPage(AircraftModelQuery query);

    AircraftModel getInfoById(String id);

    int saveAircraftModel(AircraftModel aircraftModel);

    int updateAircraftModel(AircraftModel aircraftModel);

    String getIdByDeviceModelKey(String deviceModelKey);

}