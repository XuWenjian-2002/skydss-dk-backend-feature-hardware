package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.manage.entity.ControlLinkType;
import com.skydss.manage.query.ControlLinkTypeQuery;
import com.skydss.manage.service.IControlLinkTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.core.web.controller.BaseController;

import java.util.Arrays;

/**
* 控制链路方式 4G □ 5G □无线电公用波段 □卫星通信 □ 微波通信 □ 其他 前端控制器
*
* @author yjh
* @date 2024-08-26
*/
@RestController
@RequestMapping("/controlLinkType")
public class ControlLinkTypeController extends BaseController{

    @Autowired
    private IControlLinkTypeService controlLinkTypeService;

    /**
    * 查询控制链路方式列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody ControlLinkTypeQuery controlLinkTypeQuery){
        return success(controlLinkTypeService.getControlLinkTypesPage(controlLinkTypeQuery));
    }

    /**
    * 获取控制链路方式详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(controlLinkTypeService.getInfoById(id));
    }

    /**
    * 新增控制链路方式
    */
    @Log(title = "控制链路方式管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ControlLinkType controlLinkType){
        return toAjax(controlLinkTypeService.saveControlLinkType(controlLinkType));
    }

    /**
    * 修改控制链路方式
    */
    @Log(title = "控制链路方式管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ControlLinkType controlLinkType){
        return toAjax(controlLinkTypeService.updateControlLinkType(controlLinkType));
    }

    /**
    * 删除控制链路方式
    */
    @Log(title = "控制链路方式管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(controlLinkTypeService.removeBatchByIds(Arrays.asList(ids)));
    }
}
