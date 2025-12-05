package com.skydss.flightcontrol.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.flightcontrol.service.IDockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@Tag(name = "机场控制模块")
public class DockController extends BaseController {

    @Autowired
    private IDockService dockService;

    @Operation(summary = "开始任务")
    @Log(title = "开始任务", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/task/start")
    public AjaxResult taskStart(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.taskStart(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "打开舱门")
    @Log(title = "打开舱门", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/open")
    public AjaxResult open(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.open(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "关闭舱门")
    @Log(title = "关闭舱门", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/close")
    public AjaxResult close(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.close(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "机库复位")
    @Log(title = "机库复位", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/reset")
    public AjaxResult reset(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.reset(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "无人机开机")
    @Log(title = "无人机开机", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/drone/open")
    public AjaxResult droneOpen(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.droneOpen(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "无人机关机")
    @Log(title = "无人机关机", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/drone/close")
    public AjaxResult droneClose(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.droneClose(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "启动充电")
    @Log(title = "启动充电", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/charge/open")
    public AjaxResult chargeOpen(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.chargeOpen(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "结束充电")
    @Log(title = "结束充电", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/charge/close")
    public AjaxResult chargeClose(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.chargeClose(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "打开调试模式")
    @Log(title = "打开调试模式", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/debug/open")
    public AjaxResult debugOpen(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.debugOpen(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "关闭调试模式")
    @Log(title = "关闭调试模式", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/debug/close")
    public AjaxResult debugClose(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.debugClose(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "打开补光灯")
    @Log(title = "打开补光灯", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/light/open")
    public AjaxResult lightOpen(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.lightOpen(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "关闭补光灯")
    @Log(title = "关闭补光灯", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/light/close")
    public AjaxResult lightClose(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.lightClose(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "打开声光报警")
    @Log(title = "打开声光报警", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/alarm/open")
    public AjaxResult alarmOpen(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.alarmOpen(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "关闭声光报警")
    @Log(title = "关闭声光报警", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/alarm/close")
    public AjaxResult alarmClose(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.alarmClose(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "打开空调(制冷)")
    @Log(title = "打开空调(制冷)", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/air/cold/open")
    public AjaxResult airColdOpen(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.airColdOpen(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "打开空调(制热)")
    @Log(title = "打开空调(制热)", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/air/hot/open")
    public AjaxResult airHotOpen(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.airHotOpen(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "关闭空调")
    @Log(title = "关闭空调", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/air/close")
    public AjaxResult airClose(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.airClose(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "一键返航")
    @Log(title = "一键返航", businessType = BusinessType.OTHER)
    @GetMapping("/dock/control/returnHome")
    public AjaxResult returnHome(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = dockService.returnHome(sn);
        return AjaxResult.success(result);
    }
}