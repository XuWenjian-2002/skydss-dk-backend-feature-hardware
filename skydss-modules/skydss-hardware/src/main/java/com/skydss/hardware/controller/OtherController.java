package com.skydss.hardware.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.hardware.domain.form.OtherAddForm;
import com.skydss.hardware.domain.form.OtherQueryForm;
import com.skydss.hardware.domain.form.OtherUpdateForm;
import com.skydss.hardware.domain.form.StatusForm;
import com.skydss.hardware.domain.vo.OtherVO;
import com.skydss.hardware.service.IOtherService;
import com.skydss.system.api.model.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
*/
@RestController
@Tag(name = "其它设备管理模块", description = "提供其它设备增删改查接口")
public class OtherController extends BaseController{

    @Autowired
    private IOtherService otherService;

    @Operation(summary = "分页查询其它设备")
    @Log(title = "其它设备管理", businessType = BusinessType.OTHER)
    @PostMapping("/other/list")
    public AjaxResult list(@RequestBody OtherQueryForm otherForm){
        if (otherForm.getPage() == null || otherForm.getPage() < 1) {
            otherForm.setPage(1);
        }
        if (otherForm.getSize() == null || otherForm.getSize() < 1) {
            otherForm.setSize(20);
        }
        IPage<OtherVO> list = otherService.list(otherForm);
        return success(list);
    }

    @Operation(summary = "添加其它设备")
    @Log(title = "其它设备管理", businessType = BusinessType.INSERT)
    @PostMapping("/other/add")
    public AjaxResult add(@RequestBody @Valid OtherAddForm otherForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = otherService.add(otherForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新其它设备")
    @Log(title = "其它设备管理", businessType = BusinessType.UPDATE)
    @PutMapping("/other/update")
    public AjaxResult update(@RequestBody @Valid OtherUpdateForm otherForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = otherService.update(otherForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新其它设备状态")
    @Log(title = "其它设备管理", businessType = BusinessType.UPDATE)
    @PutMapping("/other/updateStatus")
    public AjaxResult updateStatus(@RequestBody @Valid StatusForm statusForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = otherService.updateStatus(statusForm.getId(), statusForm.getStatus(), user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

}
