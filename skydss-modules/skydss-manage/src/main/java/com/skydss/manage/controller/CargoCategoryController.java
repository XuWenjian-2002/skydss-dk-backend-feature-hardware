package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.manage.entity.CargoCategory;
import com.skydss.manage.query.CargoCategoryQuery;
import com.skydss.manage.service.ICargoCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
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
* 货物分类 前端控制器
*
* @author yjh
* @date 2024-08-09
*/
@RestController
@RequestMapping("/cargoCategory")
public class CargoCategoryController extends BaseController{

    @Autowired
    private ICargoCategoryService cargoCategoryService;

    /**
    * 查询货物分类列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody CargoCategoryQuery cargoCategoryQuery){
        return success(cargoCategoryService.getCargoCategorysPage(cargoCategoryQuery));
    }

    /**
    * 获取货物分类详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(cargoCategoryService.getInfoById(id));
    }

    /**
    * 新增货物分类
    */
    @Log(title = "货物分类管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody CargoCategory cargoCategory){
        return toAjax(cargoCategoryService.saveCargoCategory(cargoCategory));
    }

    /**
    * 修改货物分类
    */
    @Log(title = "货物分类管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CargoCategory cargoCategory){
        return toAjax(cargoCategoryService.updateCargoCategory(cargoCategory));
    }

    /**
    * 删除货物分类
    */
    @Log(title = "货物分类管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(cargoCategoryService.removeBatchByIds(Arrays.asList(ids)));
    }
}
