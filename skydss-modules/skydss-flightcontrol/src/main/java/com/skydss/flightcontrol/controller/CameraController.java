package com.skydss.flightcontrol.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.flightcontrol.domain.vo.CameraVO;
import com.skydss.flightcontrol.service.ICameraService;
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
@Tag(name = "相机控制模块")
public class CameraController extends BaseController {

    @Autowired
    private ICameraService cameraService;

    @Operation(summary = "模式切换")
    @Log(title = "模式切换", businessType = BusinessType.OTHER)
    @GetMapping("/camera/control/mode")
    public AjaxResult mode(@RequestParam @NotBlank(message = "sn不能为空") String sn,
                           @RequestParam @NotBlank(message = "模式不能为空") Integer mode) {
        String result = cameraService.mode(sn, mode);
        return AjaxResult.success(result);
    }

    @Operation(summary = "拍照")
    @Log(title = "拍照", businessType = BusinessType.OTHER)
    @GetMapping("/camera/control/photos")
    public AjaxResult photos(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = cameraService.photos(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "开始录像")
    @Log(title = "开始录像", businessType = BusinessType.OTHER)
    @GetMapping("/camera/control/video/start")
    public AjaxResult videoStart(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = cameraService.videoStart(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "结束录像")
    @Log(title = "结束录像", businessType = BusinessType.OTHER)
    @GetMapping("/camera/control/video/stop")
    public AjaxResult videoStop(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = cameraService.videoStop(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "变焦")
    @Log(title = "变焦", businessType = BusinessType.OTHER)
    @GetMapping("/camera/control/zoom")
    public AjaxResult zoom(@RequestParam @NotBlank(message = "sn不能为空") String sn,
                           @RequestParam @NotBlank(message = "变焦不能为空") Integer zoom) {
        String result = cameraService.zoom(sn, zoom);
        return AjaxResult.success(result);
    }

    @Operation(summary = "清晰度")
    @Log(title = "清晰度", businessType = BusinessType.OTHER)
    @GetMapping("/camera/control/clarity")
    public AjaxResult clarity(@RequestParam @NotBlank(message = "sn不能为空") String sn,
                              @RequestParam @NotBlank(message = "清晰度不能为空") Integer clarity) {
        String result = cameraService.clarity(sn, clarity);
        return AjaxResult.success(result);
    }

    @Operation(summary = "镜头类型")
    @Log(title = "镜头类型", businessType = BusinessType.OTHER)
    @GetMapping("/camera/control/lens")
    public AjaxResult lens(@RequestParam @NotBlank(message = "sn不能为空") String sn, @RequestParam String type) {
        String result = cameraService.lens(sn, type);
        return AjaxResult.success(result);
    }

    @Operation(summary = "获取相机的设置信息")
    @Log(title = "获取相机的设置信息", businessType = BusinessType.OTHER)
    @GetMapping("/camera/control/info")
    public AjaxResult getInfo(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        CameraVO info = cameraService.getInfo(sn);
        return AjaxResult.success(info);
    }
}