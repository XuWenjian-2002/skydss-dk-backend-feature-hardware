package com.skydss.hardware.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.hardware.domain.form.StatusForm;
import com.skydss.hardware.domain.form.TypeAddForm;
import com.skydss.hardware.domain.form.TypeQueryForm;
import com.skydss.hardware.domain.form.TypeUpdateForm;
import com.skydss.hardware.domain.vo.TypeVO;
import com.skydss.hardware.service.ITypeService;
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
@Tag(name = "设备类型管理模块", description = "提供设备类型增删改查接口")
public class TypeController extends BaseController{

    @Autowired
    private ITypeService typeService;

    @Operation(summary = "查询设备类型")
    @Log(title = "设备类型管理", businessType = BusinessType.OTHER)
    @GetMapping("/type/parentList")
    public AjaxResult parentList(){
        return success(typeService.parentList());
    }

    @Operation(summary = "查询设备类型")
    @Log(title = "设备类型管理", businessType = BusinessType.OTHER)
    @PostMapping("/type/list")
    public AjaxResult list(@RequestBody TypeQueryForm typeForm){
        if (typeForm.getPage() == null || typeForm.getPage() < 1) {
            typeForm.setPage(1);
        }
        if (typeForm.getSize() == null || typeForm.getSize() < 1) {
            typeForm.setSize(20);
        }
        IPage<TypeVO> list = typeService.list(typeForm);
        return success(list);
    }

    @Operation(summary = "添加设备类型")
    @Log(title = "设备类型管理", businessType = BusinessType.INSERT)
    @PostMapping("/type/add")
    public AjaxResult add(@RequestBody @Valid TypeAddForm typeForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = typeService.add(typeForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新设备类型")
    @Log(title = "设备类型管理", businessType = BusinessType.UPDATE)
    @PutMapping("/type/update")
    public AjaxResult update(@RequestBody @Valid TypeUpdateForm typeForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = typeService.update(typeForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新设备类型状态")
    @Log(title = "设备类型管理", businessType = BusinessType.UPDATE)
    @PutMapping("/type/updateStatus")
    public AjaxResult updateStatus(@RequestBody @Valid StatusForm statusForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = typeService.updateStatus(statusForm.getId(), statusForm.getStatus(), user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

}
