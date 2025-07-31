package com.skydss.hardware.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.hardware.domain.form.ControlBoxAddForm;
import com.skydss.hardware.domain.form.ControlBoxQueryForm;
import com.skydss.hardware.domain.form.ControlBoxUpdateForm;
import com.skydss.hardware.domain.form.StatusForm;
import com.skydss.hardware.domain.vo.ControlBoxVO;
import com.skydss.hardware.service.IControlBoxService;
import com.skydss.system.api.model.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
*/
@RestController
@Tag(name = "远程控制盒管理模块", description = "提供远程控制盒增删改查接口")
public class ControlBoxController extends BaseController{

    @Autowired
    private IControlBoxService controlBoxService;

    @Operation(summary = "分页查询远程控制盒")
    @Log(title = "远程控制盒管理", businessType = BusinessType.OTHER)
    @PostMapping("/control/list")
    public AjaxResult list(@RequestBody ControlBoxQueryForm controlBoxForm){
        if (controlBoxForm.getPage() == null || controlBoxForm.getPage() < 1) {
            controlBoxForm.setPage(1);
        }
        if (controlBoxForm.getSize() == null || controlBoxForm.getSize() < 1) {
            controlBoxForm.setSize(20);
        }
        IPage<ControlBoxVO> list = controlBoxService.list(controlBoxForm);
        return success(list);
    }

    @Operation(summary = "添加远程控制盒")
    @Log(title = "远程控制盒管理", businessType = BusinessType.INSERT)
    @PostMapping("/control/add")
    public AjaxResult add(@RequestBody @Valid ControlBoxAddForm controlBoxForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = controlBoxService.add(controlBoxForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新远程控制盒")
    @Log(title = "远程控制盒管理", businessType = BusinessType.UPDATE)
    @PutMapping("/control/update")
    public AjaxResult update(@RequestBody @Valid ControlBoxUpdateForm controlBoxForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = controlBoxService.update(controlBoxForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新远程控制盒状态")
    @Log(title = "远程控制盒管理", businessType = BusinessType.UPDATE)
    @PutMapping("/control/updateStatus")
    public AjaxResult updateStatus(@RequestBody @Valid StatusForm statusForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = controlBoxService.updateStatus(statusForm.getId(), statusForm.getStatus(), user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

}
