package com.skydss.module.skydssdatacenter.device.service;



import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.device.entity.AirportEntity;
import com.skydss.module.skydssdatacenter.device.query.AirportQuery;
import com.skydss.module.skydssdatacenter.device.query.CarrierQuery;

import java.util.List;

/**
 * 起降场
 *
 * @author YLP
 * @since 1.0.0 2024-08-29
 */
public interface AirportService extends IService<AirportEntity> {

    IPage<AirportEntity> getAirportsPage(AirportQuery query);

    List<AirportEntity> getAirportsList(AirportQuery query);

    AirportEntity getInfoById(String id);

    int saveAirport(AirportEntity entity);

    int updateAirport(AirportEntity entity);

    int importAirport(List<AirportEntity> list,boolean updateSupport, String operName);

}