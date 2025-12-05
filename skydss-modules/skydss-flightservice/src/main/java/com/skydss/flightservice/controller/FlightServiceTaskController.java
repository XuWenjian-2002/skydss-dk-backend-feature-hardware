package com.skydss.flightservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.flightservice.domain.form.*;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.flightservice.domain.vo.FlightServiceTaskVO;
import com.skydss.flightservice.domain.vo.NewFlightServiceTaskVO;
import com.skydss.system.api.model.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.skydss.flightservice.service.IFlightServiceTaskService;
import com.skydss.common.core.web.controller.BaseController;

/**
* @author yjh
* @date 2025-07-04
*/
@RestController
@Tag(name = "飞行服务管理模块", description = "提供飞行服务管理接口")
public class FlightServiceTaskController extends BaseController{

    @Autowired
    private IFlightServiceTaskService flightServiceTaskService;

    @Deprecated
    @Operation(summary = "校验航线时间的合理性",deprecated = true)
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("/validateAirlineTime")
    public AjaxResult validateAirlineTime(@RequestBody @Valid AirlineTimeForm form) {
        String result = flightServiceTaskService.validateAirlineTime(form);
        return result == null ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "根据航线、时间查询查询可用无人机列表")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("/queryAvailableDrones")
    public AjaxResult queryAvailableDrones(@RequestBody @Valid AirlineTimeForm form) {
        return flightServiceTaskService.queryAvailableDrones(form);
    }

    @Operation(summary = "发布飞行服务")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("/publish")
    public AjaxResult publishFlightService(@RequestBody @Valid FlightServicePublishForm form) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = flightServiceTaskService.publishFlightService(form, user.getUserid());
        return result == null ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "保存飞行服务模板")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.INSERT)
    @PostMapping("/saveTemplate")
    public AjaxResult saveFlightServiceTemplate(@RequestBody @Valid FlightServiceTemplateForm form) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = flightServiceTaskService.saveFlightServiceTemplate(form, user.getUserid());
        return result == null ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "修改飞行服务模板")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.UPDATE)
    @PostMapping("/updateTemplate")
    public AjaxResult updateFlightServiceTemplate(@RequestBody @Valid FlightServiceTemplateUpdateForm form) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = flightServiceTaskService.updateFlightServiceTemplate(form, user.getUserid());
        return result == null ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "根据id查询飞行服务详情")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @GetMapping("/getFlightServiceTaskById/{id}")
    public AjaxResult getFlightServiceTaskById(@PathVariable("id") Integer id) {
        NewFlightServiceTaskVO vo = flightServiceTaskService.getFlightServiceTaskById(id);
        return vo != null ? AjaxResult.success(vo) : AjaxResult.error("未找到对应的飞行服务信息");
    }

    @Operation(summary = "修改飞行服务审批状态")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.UPDATE)
    @PostMapping("/updateApproveStatus")
    public AjaxResult updateFlightServiceApproveStatus(@RequestBody @Valid FlightServiceApproveStatusForm form) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = flightServiceTaskService.updateFlightServiceApproveStatus(form, user.getUserid());
        return result == null ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "分页查询飞行服务列表（包含下属任务执行计划）")
    @Log(title = "飞行服务管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("/list")
    public AjaxResult queryFlightServiceTaskList(@RequestBody @Valid FlightServiceTaskQueryForm form) {
        IPage<FlightServiceTaskVO> page = flightServiceTaskService.queryFlightServiceTaskList(form);
        return AjaxResult.success(page);
    }

}
