package com.skydss.hardware.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.hardware.domain.enums.DeviceTypeEnum;
import com.skydss.hardware.domain.form.BindDeviceForm;
import com.skydss.hardware.domain.form.UnbindDeviceForm;
import com.skydss.hardware.domain.vo.DroneWithBindDeviceVo;
import com.skydss.hardware.service.IBindingRelationService;
import com.skydss.system.api.model.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.core.web.controller.BaseController;

import java.util.Collections;
import java.util.List;

/**
* 处理无人机与其他设备绑定关系 接口层
*
* @author yjh
* @since 2025-06-18
*/
@RestController
@Tag(name = "无人机与其他设备绑定关系管理模块", description = "提供无人机与其他设备绑定关系增删改查接口")
public class BindingRelationController extends BaseController{

    @Autowired
    private IBindingRelationService bindingRelationService;

    @Operation(summary = "添加无人机与其他设备绑定关系")
    @Log(title = "无人机与其他设备绑定关系管理", businessType = BusinessType.INSERT)
    @PostMapping("/bindingRelation/bindDevices")
    public AjaxResult bindDevices(@RequestBody BindDeviceForm bindDeviceForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = bindingRelationService.bindDevices(bindDeviceForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "解绑无人机与其他设备绑定关系")
    @Log(title = "无人机与其他设备绑定关系管理", businessType = BusinessType.UPDATE)
    @PostMapping("/bindingRelation/unbindDevices")
    public AjaxResult unbindDevices(@RequestBody UnbindDeviceForm unbindDeviceForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = bindingRelationService.unbindDevices(unbindDeviceForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "查询无人机及其绑定的设备")
    @Log(title = "无人机与其他设备绑定关系管理", businessType = BusinessType.OTHER)
    @GetMapping("/bindingRelation/listDroneWithBindDevices")
    public AjaxResult listDroneWithBindDevices(@RequestParam(required = false) Integer droneId) {
        List<Integer> droneIds = (droneId != null) ? Collections.singletonList(droneId) : Collections.emptyList();
        List<DroneWithBindDeviceVo> result = bindingRelationService.listDroneWithBindDevices(droneIds);
        return success(result);
    }

    @Operation(summary = "根据类型查出未被绑定的设备")
    @Log(title = "无人机与其他设备绑定关系管理", businessType = BusinessType.OTHER)
    @GetMapping("/bindingRelation/listUnboundDevices")
    public AjaxResult listUnboundDevices(DeviceTypeEnum deviceType) {
        List<?> result = bindingRelationService.listUnboundDevices(deviceType);
        return success(result);
    }
}
