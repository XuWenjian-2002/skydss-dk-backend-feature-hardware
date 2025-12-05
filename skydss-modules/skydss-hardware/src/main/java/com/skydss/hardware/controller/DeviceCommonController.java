package com.skydss.hardware.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.hardware.domain.enums.DeviceTypeEnum;
import com.skydss.hardware.domain.form.SnCheckForm;
import com.skydss.hardware.service.IDeviceCommonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 设备通用接口控制器
 *
 * @author yjh
 * @since 2025-08-13
 */
@RestController
@Tag(name = "设备通用接口模块", description = "提供设备通用操作接口")
public class DeviceCommonController {

    @Autowired
    private IDeviceCommonService deviceCommonService;

    @Operation(summary = "校验设备SN码是否存在")
    @Log(title = "设备通用操作", businessType = BusinessType.OTHER)
    @GetMapping("/deviceCommon/checkSn")
    public AjaxResult checkSn(@Valid SnCheckForm snCheckForm) {
        // 直接从表单对象中获取参数
        boolean exists = deviceCommonService.checkSnExists(snCheckForm.getDeviceType(), snCheckForm.getSn());
        return AjaxResult.success(exists);
    }

    @Operation(summary = "获取指定设备类型的所有品牌")
    @Log(title = "设备通用操作", businessType = BusinessType.OTHER)
    @GetMapping("/deviceCommon/getAllBrands")
    public AjaxResult getAllBrands(@RequestParam @NotBlank(message = "设备类型不能为空")  DeviceTypeEnum deviceType) {
        List<String> brands = deviceCommonService.getAllBrands(deviceType);
        return AjaxResult.success(brands);
    }

    @Operation(summary = "获取指定设备类型的所有型号")
    @Log(title = "设备通用操作", businessType = BusinessType.OTHER)
    @GetMapping("/deviceCommon/getAllModels")
    public AjaxResult getAllModels(@RequestParam @NotBlank(message = "设备类型不能为空")  DeviceTypeEnum deviceType) {
        List<String> models = deviceCommonService.getAllModels(deviceType);
        return AjaxResult.success(models);
    }

}