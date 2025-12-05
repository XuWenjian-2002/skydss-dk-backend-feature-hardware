package com.skydss.flightcontrol.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.flightcontrol.domain.request.GimbalRequest;
import com.skydss.flightcontrol.service.IGimbalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@Validated
@Tag(name = "云台控制模块")
public class GimbalController extends BaseController {

    @Autowired
    private IGimbalService gimbalService;

    @Operation(summary = "复位")
    @Log(title = "复位", businessType = BusinessType.OTHER)
    @GetMapping("/gimbal/control/reset")
    public AjaxResult reset(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = gimbalService.reset(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "退出实时控制模式")
    @Log(title = "退出实时控制模式", businessType = BusinessType.OTHER)
    @GetMapping("/gimbal/control/exit/direction")
    public AjaxResult exitDirection(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = gimbalService.exitDirection(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "方向控制")
    @Log(title = "方向控制", businessType = BusinessType.OTHER)
    @PostMapping("/gimbal/control/direction")
    public AjaxResult direction(@Valid @RequestBody GimbalRequest request) {
        String result = gimbalService.direction(request);
        return AjaxResult.success(result);
    }
}