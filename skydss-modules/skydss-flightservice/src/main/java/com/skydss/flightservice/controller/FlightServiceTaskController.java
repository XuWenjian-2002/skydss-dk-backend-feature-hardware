package com.skydss.flightservice.controller;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.flightservice.domain.form.FlightServicePublishForm;
import com.skydss.flightservice.domain.vo.DroneVO;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.flightservice.domain.form.AirlineTimeForm;
import com.skydss.system.api.model.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.skydss.flightservice.service.IFlightServiceTaskService;
import com.skydss.common.core.web.controller.BaseController;

import java.util.List;

/**
* @author yjh
* @date 2025-07-04
*/
@RestController
@Tag(name = "飞行服务管理模块", description = "提供飞行服务管理接口")
public class FlightServiceTaskController extends BaseController{

    @Autowired
    private IFlightServiceTaskService flightServiceTaskService;

    @Operation(summary = "校验航线时间的合理性")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("validateAirlineTime")
    public AjaxResult validateAirlineTime(@Valid @RequestBody AirlineTimeForm form) {
        String result = flightServiceTaskService.validateAirlineTime(form);
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "查询可用无人机")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("/queryAvailableDrones")
    public AjaxResult queryAvailableDrones(@RequestBody @Valid AirlineTimeForm form) {
        List<DroneVO> drones = flightServiceTaskService.queryAvailableDrones(form);
        return AjaxResult.success(drones);
    }

    @Operation(summary = "发布飞行服务")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("/publish")
    public AjaxResult publishFlightService(@RequestBody FlightServicePublishForm form) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = flightServiceTaskService.publishFlightService(form, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

}
