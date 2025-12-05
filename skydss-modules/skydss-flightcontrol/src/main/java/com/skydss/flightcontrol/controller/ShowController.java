package com.skydss.flightcontrol.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.flightcontrol.domain.vo.*;
import com.skydss.flightcontrol.service.IShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@Tag(name = "显示信息模块")
public class ShowController extends BaseController {

    @Autowired
    private IShowService showService;

    @Operation(summary = "显示信息:实时视频地址")
    @Log(title = "显示信息:实时视频地址", businessType = BusinessType.OTHER)
    @GetMapping("/show/video/url")
    public AjaxResult videoUrl(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        List<VideoUrlVO> data = showService.getVideoUrl(sn);
        return AjaxResult.success(data);
    }

    @Operation(summary = "显示信息:机场")
    @Log(title = "显示信息:机场", businessType = BusinessType.OTHER)
    @GetMapping("/show/control/dock")
    public AjaxResult dock(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        DockStateVO data = showService.getDockInfo(sn);
        return AjaxResult.success(data);
    }

    @Operation(summary = "显示信息:无人机")
    @Log(title = "显示信息:无人机", businessType = BusinessType.OTHER)
    @GetMapping("/show/control/drone")
    public AjaxResult drone(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        DroneStateVO data = showService.getDroneInfo(sn);
        return AjaxResult.success(data);
    }

    @Operation(summary = "显示信息:无人机位置")
    @Log(title = "显示信息:无人机位置", businessType = BusinessType.OTHER)
    @GetMapping("/show/control/drone/location")
    public AjaxResult droneLocation(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        DroneLocationVO data = showService.getDroneLocation(sn);
        return AjaxResult.success(data);
    }

    @Operation(summary = "显示信息:无人机状态")
    @Log(title = "显示信息:无人机状态", businessType = BusinessType.OTHER)
    @GetMapping("/show/control/drone/status")
    public AjaxResult droneStatus(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        Object data = showService.getDroneStatus(sn);
        return AjaxResult.success(data);
    }

    @Operation(summary = "显示信息:在线设备")
    @Log(title = "显示信息:在线设备", businessType = BusinessType.OTHER)
    @GetMapping("/show/online/devices")
    public AjaxResult onlineDevices() {
        List<String> data = showService.getOnlineDevices();
        return AjaxResult.success(data);
    }
}