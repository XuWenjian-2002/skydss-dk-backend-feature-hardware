package com.skydss.flightservice.service;

import com.skydss.flightservice.domain.form.FlightServicePublishForm;
import com.skydss.flightservice.domain.vo.DroneVO;
import com.skydss.flightservice.domain.form.AirlineTimeForm;
import com.skydss.flightservice.domain.entity.FlightServiceTaskEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 飞行服务任务主表
 *
 * @author yjh 
 * @since 2025-07-04
 */
public interface IFlightServiceTaskService extends IService<FlightServiceTaskEntity> {

    String validateAirlineTime(AirlineTimeForm form);

    List<DroneVO> queryAvailableDrones(AirlineTimeForm form);

    String publishFlightService(FlightServicePublishForm form, Long userid);
}