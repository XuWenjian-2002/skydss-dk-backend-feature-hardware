package com.skydss.system.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.system.domain.SysCompany;
import com.skydss.system.query.SysCompanyQuery;
import com.skydss.system.service.ISysCompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

/**
* 机构管理 前端控制器
*
* @author YLP
* @date 2025-02-25
*/
@RestController
@RequestMapping("/sysCompany")
public class SysCompanyController extends BaseController{

    @Autowired
    private ISysCompanyService sysCompanyService;

    /**
    * 查询机构列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody SysCompanyQuery sysCompanyQuery){
        return success(sysCompanyService.getSysCompanysPage(sysCompanyQuery));
    }

    /**
    * 获取机构详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(sysCompanyService.getInfoById(id));
    }

    /**
    * 新增机构
    */
    @Log(title = "sys_company管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysCompany sysCompany){
        return toAjax(sysCompanyService.saveSysCompany(sysCompany));
    }

    /**
    * 修改机构
    */
    @Log(title = "sys_company管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysCompany sysCompany){
        return toAjax(sysCompanyService.updateSysCompany(sysCompany));
    }

    /**
    * 删除机构
    */
    @Log(title = "sys_company管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(sysCompanyService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 获取机构树形列表
     */
    @RequestMapping("/tree")
    public AjaxResult getTreeList(){

        return AjaxResult.success(sysCompanyService.getList());
    }
}
