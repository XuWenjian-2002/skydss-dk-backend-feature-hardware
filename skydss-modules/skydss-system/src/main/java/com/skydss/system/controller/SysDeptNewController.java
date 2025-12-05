package com.skydss.system.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.system.domain.SysDeptNew;
import com.skydss.system.query.SysDeptNewQuery;
import com.skydss.system.service.ISysDeptNewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

/**
* 新部门表 前端控制器
*
* @author YLP
* @date 2025-03-17
*/
@RestController
@RequestMapping("/sysDeptNew")
public class SysDeptNewController extends BaseController{

    @Autowired
    private ISysDeptNewService sysDeptNewService;

    /**
    * 查询部门列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody SysDeptNewQuery sysDeptNewQuery){
        return success(sysDeptNewService.getSysDeptNewsPage(sysDeptNewQuery));
    }

    /**
    * 获取部门详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(sysDeptNewService.getInfoById(id));
    }

    /**
    * 新增部门
    */
    @Log(title = "sys_dept_new管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysDeptNew sysDeptNew){
        return toAjax(sysDeptNewService.saveSysDeptNew(sysDeptNew));
    }

    /**
    * 修改部门
    */
    @Log(title = "sys_dept_new管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysDeptNew sysDeptNew){
        return toAjax(sysDeptNewService.updateSysDeptNew(sysDeptNew));
    }

    /**
    * 删除部门
    */
    @Log(title = "sys_dept_new管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(sysDeptNewService.removeBatchByIds(Arrays.asList(ids)));
    }
}
