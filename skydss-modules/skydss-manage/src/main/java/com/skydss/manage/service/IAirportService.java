package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.AirportQuery;
import com.skydss.manage.entity.Airport;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 起降场
 *
 * @author yjh 
 * @since 2024-08-21
 */
public interface IAirportService extends IService<Airport> {

    IPage<Airport> getAirportsPage(AirportQuery query);

    Airport getInfoById(String id);

    int saveAirport(Airport airport);

    int updateAirport(Airport airport);

    Airport getInfoBySn(String sn);
}