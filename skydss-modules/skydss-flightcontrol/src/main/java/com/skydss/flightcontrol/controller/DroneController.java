package com.skydss.flightcontrol.controller;

import com.skydss.common.core.utils.ip.IpUtils;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.flightcontrol.domain.request.DroneRequest;
import com.skydss.flightcontrol.service.IDroneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@Tag(name = "无人机控制模块")
public class DroneController extends BaseController {

    @Autowired
    private IDroneService droneService;

    @Operation(summary = "一键起飞")
    @Log(title = "一键起飞", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/takeOff")
    public AjaxResult takeOff(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.takeOff(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "指点飞行")
    @Log(title = "指点飞行", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/advise")
    public AjaxResult advise(@RequestParam @NotBlank(message = "sn不能为空") String sn,
                             @RequestParam @NotBlank(message = "经度不能为空") String longitude,
                             @RequestParam @NotBlank(message = "纬度不能为空") String latitude,
                             @RequestParam @NotNull(message = "绝对高度不能为空") Integer absoluteHeight,
                             @RequestParam @NotNull(message = "相对高度不能为空") Integer relativeHeight) {
        String result = droneService.advise(sn, longitude, latitude, absoluteHeight, relativeHeight);
        return AjaxResult.success(result);
    }

    @Operation(summary = "航线暂停")
    @Log(title = "航线暂停", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/pause")
    public AjaxResult pause(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.pause(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "航线恢复")
    @Log(title = "航线恢复", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/recover")
    public AjaxResult recover(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.recover(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "返航")
    @Log(title = "返航", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/returnHome")
    public AjaxResult returnHome(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.returnHome(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "取消返航")
    @Log(title = "取消返航", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/returnHomeCancel")
    public AjaxResult returnHomeCancel(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.returnHomeCancel(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "飞行控制权")
    @Log(title = "飞行控制权", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/power/fly")
    public AjaxResult powerFly(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.powerFly(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "载荷控制权")
    @Log(title = "载荷控制权", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/power/load")
    public AjaxResult powerLoad(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.powerLoad(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "进入实时控制模式")
    @Log(title = "进入实时控制模式", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/enter/direction")
    public AjaxResult enterDirection(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.enterDirection(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "退出实时控制模式")
    @Log(title = "退出实时控制模式", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/exit/direction")
    public AjaxResult exitDirection(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.exitDirection(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "方向控制")
    @Log(title = "方向控制", businessType = BusinessType.OTHER)
    @PostMapping("/drone/control/direction")
    public AjaxResult direction(@Valid @RequestBody DroneRequest request, HttpServletRequest httpServletRequest) {
        // 获取客户端IP
        String ipAddr = IpUtils.getIpAddr(httpServletRequest);
        String result = droneService.direction(request, ipAddr);
        return AjaxResult.success(result);
    }

    @Operation(summary = "急停")
    @Log(title = "急停", businessType = BusinessType.OTHER)
    @GetMapping("/drone/control/urgent/stop")
    public AjaxResult urgentStop(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = droneService.urgentStop(sn);
        return AjaxResult.success(result);
    }
}