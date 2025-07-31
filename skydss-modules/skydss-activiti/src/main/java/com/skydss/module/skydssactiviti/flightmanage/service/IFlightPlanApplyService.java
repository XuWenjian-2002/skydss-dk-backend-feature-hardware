package com.skydss.module.skydssactiviti.flightmanage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssactiviti.flightmanage.query.FlightPlanApplyQuery;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApply;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.HashMap;
import java.util.List;

/**
 * 飞行计划申请表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-09-20
 */
public interface IFlightPlanApplyService extends IService<FlightPlanApply> {

    IPage<FlightPlanApply> getFlightPlanApplysPage(FlightPlanApplyQuery query);

    FlightPlanApply getInfoById(String id);

    String getFlightPlanApplyId(FlightPlanApply flightPlanApply);

    int saveFlightPlanApply(FlightPlanApply flightPlanApply);

    int saveFlightPlanApplyById(String id);

    int updateFlightPlanApply(FlightPlanApply flightPlanApply);

    HashMap<String, Object> getInfoListById(String id);

    List<FlightPlanApply> getFlightPlanApplys(String day);
}