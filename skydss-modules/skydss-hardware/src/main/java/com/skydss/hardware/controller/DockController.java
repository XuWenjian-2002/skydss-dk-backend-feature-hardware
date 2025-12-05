package com.skydss.hardware.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.hardware.domain.form.DockAddForm;
import com.skydss.hardware.domain.form.DockQueryForm;
import com.skydss.hardware.domain.form.DockUpdateForm;
import com.skydss.hardware.domain.form.StatusForm;
import com.skydss.hardware.domain.vo.DockVO;
import com.skydss.hardware.service.IDockService;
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
@Tag(name = "机杨管理模块", description = "提供机杨增删改查接口")
public class DockController extends BaseController{

    @Autowired
    private IDockService dockService;

    @Operation(summary = "分页查询机杨")
    @Log(title = "机杨管理", businessType = BusinessType.OTHER)
    @PostMapping("/dock/list")
    public AjaxResult list(@RequestBody DockQueryForm dockForm){
        if (dockForm.getPage() == null || dockForm.getPage() < 1) {
            dockForm.setPage(1);
        }
        if (dockForm.getSize() == null || dockForm.getSize() < 1) {
            dockForm.setSize(20);
        }
        IPage<DockVO> list = dockService.list(dockForm);
        return success(list);
    }

    @Operation(summary = "添加机杨")
    @Log(title = "机杨管理", businessType = BusinessType.INSERT)
    @PostMapping("/dock/add")
    public AjaxResult add(@RequestBody @Valid DockAddForm dockForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = dockService.add(dockForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新机杨")
    @Log(title = "机杨管理", businessType = BusinessType.UPDATE)
    @PutMapping("/dock/update")
    public AjaxResult update(@RequestBody @Valid DockUpdateForm dockForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = dockService.update(dockForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新机杨状态")
    @Log(title = "机杨管理", businessType = BusinessType.UPDATE)
    @PutMapping("/dock/updateStatus")
    public AjaxResult updateStatus(@RequestBody @Valid StatusForm statusForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = dockService.updateStatus(statusForm.getId(), statusForm.getStatus(), user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

}
