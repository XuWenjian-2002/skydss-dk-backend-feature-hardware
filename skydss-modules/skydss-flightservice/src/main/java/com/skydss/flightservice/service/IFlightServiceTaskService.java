package com.skydss.flightservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.flightservice.domain.form.*;
import com.skydss.flightservice.domain.entity.FlightServiceTaskEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.flightservice.domain.vo.FlightServiceTaskVO;
import com.skydss.flightservice.domain.vo.NewFlightServiceTaskVO;


/**
 * 飞行服务任务主表
 *
 * @author yjh 
 * @since 2025-07-04
 */
public interface IFlightServiceTaskService extends IService<FlightServiceTaskEntity> {

    String validateAirlineTime(AirlineTimeForm form);

    AjaxResult queryAvailableDrones(AirlineTimeForm form);

    String publishFlightService(FlightServicePublishForm form, Long userId);

    String saveFlightServiceTemplate(FlightServiceTemplateForm form, Long userId);

    String updateFlightServiceTemplate(FlightServiceTemplateUpdateForm form, Long userid);

    NewFlightServiceTaskVO getFlightServiceTaskById(Integer id);

    String updateFlightServiceApproveStatus(FlightServiceApproveStatusForm form, Long userid);

    IPage<FlightServiceTaskVO> queryFlightServiceTaskList(FlightServiceTaskQueryForm form);

}