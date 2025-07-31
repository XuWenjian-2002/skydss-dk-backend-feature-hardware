package com.skydss.hardware.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.hardware.domain.form.DroneAddForm;
import com.skydss.hardware.domain.form.DroneQueryForm;
import com.skydss.hardware.domain.form.DroneUpdateForm;
import com.skydss.hardware.domain.form.StatusForm;
import com.skydss.hardware.domain.vo.DroneVO;
import com.skydss.hardware.service.IDroneService;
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
@Tag(name = "无人机管理模块", description = "提供无人机增删改查接口")
public class DroneController extends BaseController{

    @Autowired
    private IDroneService droneService;

    @Operation(summary = "分页查询无人机")
    @Log(title = "无人机管理", businessType = BusinessType.OTHER)
    @PostMapping("/drone/list")
    public AjaxResult list(@RequestBody DroneQueryForm droneForm){
        if (droneForm.getPage() == null || droneForm.getPage() < 1) {
            droneForm.setPage(1);
        }
        if (droneForm.getSize() == null || droneForm.getSize() < 1) {
            droneForm.setSize(20);
        }
        IPage<DroneVO> list = droneService.list(droneForm);
        return success(list);
    }

    @Operation(summary = "添加无人机")
    @Log(title = "无人机管理", businessType = BusinessType.INSERT)
    @PostMapping("/drone/add")
    public AjaxResult add(@RequestBody @Valid DroneAddForm droneForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = droneService.add(droneForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新无人机")
    @Log(title = "无人机管理", businessType = BusinessType.UPDATE)
    @PutMapping("/drone/update")
    public AjaxResult update(@RequestBody @Valid DroneUpdateForm droneForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = droneService.update(droneForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新无人机状态")
    @Log(title = "无人机管理", businessType = BusinessType.UPDATE)
    @PutMapping("/drone/updateStatus")
    public AjaxResult updateStatus(@RequestBody @Valid StatusForm statusForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = droneService.updateStatus(statusForm.getId(), statusForm.getStatus(), user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

}
