package com.skydss.module.skydssactiviti.flightmanage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssactiviti.flightmanage.entity.AircraftOperator;
import com.skydss.module.skydssactiviti.flightmanage.query.AircraftOperatorQuery;


/**
 * 无人机操控员登记信息
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-14
 */
public interface IAircraftOperatorService extends IService<AircraftOperator> {

    IPage<AircraftOperator> getAircraftOperatorsPage(AircraftOperatorQuery query);

    IPage<AircraftOperator> getAircraftOperatorsPageByAircraftOperatorQuery(AircraftOperatorQuery query);

    AircraftOperator getInfoById(String id);

    int saveAircraftOperator(AircraftOperator aircraftOperator);

    int updateAircraftOperator(AircraftOperator aircraftOperator);
}