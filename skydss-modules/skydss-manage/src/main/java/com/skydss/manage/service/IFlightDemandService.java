package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.manage.entity.FlightDemand;
import com.skydss.manage.query.FlightDemandQuery;


/**
 * <p>
 * 飞行需求 服务类
 * </p>
 *
 * @author yjh
 * @since 2024-08-07
 */
public interface IFlightDemandService extends IService<FlightDemand> {

    IPage<FlightDemand> getFlightDemandsPage(FlightDemandQuery query);

    FlightDemand getInfoById(String id);

    int saveFlightDemand(FlightDemand flightDemand);

    int updateFlightDemand(FlightDemand flightDemand);
}
