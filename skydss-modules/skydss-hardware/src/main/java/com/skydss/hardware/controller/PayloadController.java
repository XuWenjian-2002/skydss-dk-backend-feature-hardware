package com.skydss.hardware.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.hardware.domain.form.PayloadAddForm;
import com.skydss.hardware.domain.form.PayloadQueryForm;
import com.skydss.hardware.domain.form.PayloadUpdateForm;
import com.skydss.hardware.domain.form.StatusForm;
import com.skydss.hardware.domain.vo.PayloadVO;
import com.skydss.hardware.service.IPayloadService;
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
@Tag(name = "挂载设备管理模块", description = "提供挂载设备增删改查接口")
public class PayloadController extends BaseController{

    @Autowired
    private IPayloadService payloadService;

    @Operation(summary = "分页查询挂载设备")
    @Log(title = "挂载设备管理", businessType = BusinessType.OTHER)
    @PostMapping("/payload/list")
    public AjaxResult list(@RequestBody PayloadQueryForm payloadForm){
        if (payloadForm.getPage() == null || payloadForm.getPage() < 1) {
            payloadForm.setPage(1);
        }
        if (payloadForm.getSize() == null || payloadForm.getSize() < 1) {
            payloadForm.setSize(20);
        }
        IPage<PayloadVO> list = payloadService.list(payloadForm);
        return success(list);
    }

    @Operation(summary = "添加挂载设备")
    @Log(title = "挂载设备管理", businessType = BusinessType.INSERT)
    @PostMapping("/payload/add")
    public AjaxResult add(@RequestBody @Valid PayloadAddForm payloadForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = payloadService.add(payloadForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新挂载设备")
    @Log(title = "挂载设备管理", businessType = BusinessType.UPDATE)
    @PutMapping("/payload/update")
    public AjaxResult update(@RequestBody @Valid PayloadUpdateForm payloadForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = payloadService.update(payloadForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新挂载设备状态")
    @Log(title = "挂载设备管理", businessType = BusinessType.UPDATE)
    @PutMapping("/payload/updateStatus")
    public AjaxResult updateStatus(@RequestBody @Valid StatusForm statusForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = payloadService.updateStatus(statusForm.getId(), statusForm.getStatus(), user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

}
