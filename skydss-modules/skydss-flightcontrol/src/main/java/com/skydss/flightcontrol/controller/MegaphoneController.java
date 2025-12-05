package com.skydss.flightcontrol.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.flightcontrol.domain.request.MegaphoneRequest;
import com.skydss.flightcontrol.service.IMegaphoneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@Validated
@Tag(name = "喊话控制模块")
public class MegaphoneController extends BaseController {

    @Autowired
    private IMegaphoneService megaphoneService;

    @Operation(summary = "文本")
    @Log(title = "文本", businessType = BusinessType.OTHER)
    @PostMapping("/megaphone/control/shout")
    public AjaxResult shout(@Valid @RequestBody MegaphoneRequest request) {
        String result = megaphoneService.shout(request);
        return AjaxResult.success(result);
    }

    @Operation(summary = "重新播放")
    @Log(title = "重新播放", businessType = BusinessType.OTHER)
    @GetMapping("/megaphone/control/replay")
    public AjaxResult replay(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = megaphoneService.replay(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "停止播放")
    @Log(title = "停止播放", businessType = BusinessType.OTHER)
    @GetMapping("/megaphone/control/stop")
    public AjaxResult stop(@RequestParam @NotBlank(message = "sn不能为空") String sn) {
        String result = megaphoneService.stop(sn);
        return AjaxResult.success(result);
    }

    @Operation(summary = "播放模式")
    @Log(title = "播放模式", businessType = BusinessType.OTHER)
    @GetMapping("/megaphone/control/mode")
    public AjaxResult mode(@RequestParam @NotBlank(message = "sn不能为空") String sn,
                           @RequestParam @NotNull(message = "播放模式不能为空") Boolean mode) {
        String result = megaphoneService.mode(sn, mode);
        return AjaxResult.success(result);
    }

    @Operation(summary = "音量")
    @Log(title = "音量", businessType = BusinessType.OTHER)
    @GetMapping("/megaphone/control/volume")
    public AjaxResult volume(@RequestParam @NotBlank(message = "sn不能为空") String sn,
                             @RequestParam @NotNull(message = "音量不能为空") Integer volume) {
        String result = megaphoneService.volume(sn, volume);
        return AjaxResult.success(result);
    }

    @Operation(summary = "语音")
    @Log(title = "语音", businessType = BusinessType.OTHER)
    @PostMapping(value = "/megaphone/control/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AjaxResult audio(@RequestParam @NotBlank(message = "sn不能为空") String sn,
            @RequestParam @NotNull(message = "音频文件不能为空") MultipartFile audio) {
        String result = megaphoneService.audio(sn, audio);
        return AjaxResult.success(result);
    }
}