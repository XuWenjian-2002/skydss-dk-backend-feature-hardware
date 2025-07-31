package com.skydss.module.skydssdatacenter.flight.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.flight.entity.FlightRecord;
import com.skydss.module.skydssdatacenter.flight.query.FlightRecordQuery;


import java.util.List;

/**
 * 飞行记录
 *
 * @author YLP
 * @since 2024-09-03
 */
public interface IFlightRecordService extends IService<FlightRecord> {

    IPage<FlightRecord> getFlightRecordsPage(FlightRecordQuery query);

    List<FlightRecord> getFlightRecordsList(FlightRecordQuery query);

    FlightRecord getInfoById(String id);

    int saveFlightRecord(FlightRecord flightRecord);

    int updateFlightRecord(FlightRecord flightRecord);

    String importFlightRecord(List<FlightRecord> list, boolean updateSupport, String operName);
}