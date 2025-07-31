package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.FlightRecordQuery;
import com.skydss.manage.entity.FlightRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 飞行记录
 *
 * @author yjh 
 * @since 2024-09-02
 */
public interface IFlightRecordService extends IService<FlightRecord> {

    IPage<FlightRecord> getFlightRecordsPage(FlightRecordQuery query);

    FlightRecord getInfoById(String id);

    int saveFlightRecord(FlightRecord flightRecord);

    int updateFlightRecord(FlightRecord flightRecord);

    List<FlightRecord> getInfoByPlanId(String flightPlanId);
}