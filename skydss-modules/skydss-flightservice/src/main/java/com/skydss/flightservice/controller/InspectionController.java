package com.skydss.flightservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.flightservice.domain.form.*;
import com.skydss.flightservice.domain.vo.InspectionVO;
import com.skydss.system.api.model.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.skydss.flightservice.service.IInspectionService;
import com.skydss.common.core.web.controller.BaseController;

import java.util.List;

/**
* @author yjh
* @since 2025-06-30
*/
@RestController
@Tag(name = "巡检管理模块", description = "提供巡检增删改查接口")
public class InspectionController extends BaseController{

    @Autowired
    private IInspectionService inspectionService;

    @Operation(summary = "分页查询巡检模版")
    @Log(title = "巡检管理", businessType = BusinessType.OTHER)
    @PostMapping("/inspection/list")
    public AjaxResult list(@RequestBody InspectionQueryForm inspectionQueryForm){
        if (inspectionQueryForm.getPage() == null || inspectionQueryForm.getPage() < 1) {
            inspectionQueryForm.setPage(1);
        }
        if (inspectionQueryForm.getSize() == null || inspectionQueryForm.getSize() < 1) {
            inspectionQueryForm.setSize(20);
        }
        IPage<InspectionVO> list = inspectionService.list(inspectionQueryForm);

        return success(list);
    }

    @Operation(summary = "查询所有巡检")
    @Log(title = "巡检管理", businessType = BusinessType.OTHER)
    @GetMapping("/inspection/listAll")
    public AjaxResult listAll() {
        List<InspectionVO> list = inspectionService.listAll();
        return success(list);
    }


    @Operation(summary = "获取巡检详细信息")
    @Log(title = "巡检管理", businessType = BusinessType.OTHER)
    @GetMapping("/inspection/{id}")
    public AjaxResult getInfoById(@PathVariable("id") Integer id){
        InspectionVO inspectionVO = inspectionService.getInfoById(id);
        return success(inspectionVO);
    }

    @Operation(summary = "添加巡检")
    @Log(title = "巡检管理", businessType = BusinessType.INSERT)
    @PostMapping("/inspection/add")
    public AjaxResult add(@RequestBody @Valid InspectionAddForm inspectionAddForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = inspectionService.add(inspectionAddForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新巡检")
    @Log(title = "巡检管理", businessType = BusinessType.UPDATE)
    @PutMapping("/inspection/update")
    public AjaxResult update(@RequestBody InspectionForm inspectionTempUpdateForm){
        LoginUser user = SecurityUtils.getLoginUser();
        String result = inspectionService.update(inspectionTempUpdateForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新巡检状态")
    @Log(title = "巡检管理", businessType = BusinessType.UPDATE)
    @PutMapping("/inspection/updateStatus")
    public AjaxResult updateStatus(@RequestBody @Valid StatusForm statusForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = inspectionService.updateStatus(statusForm.getId(), statusForm.getStatus(), user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

}
