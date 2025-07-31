package com.skydss.system.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.system.domain.SysTenant;
import com.skydss.system.query.SysTenantQuery;
import com.skydss.system.service.ISysTenantService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 租户表 前端控制器
*
* @author YLP
* @date 2025-02-25
*/
@RestController
@RequestMapping("/sysTenant")
public class SysTenantController extends BaseController{

    @Autowired
    private ISysTenantService sysTenantService;

    /**
    * 查询sys_tenant列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody SysTenantQuery sysTenantQuery){
        return success(sysTenantService.getSysTenantsPage(sysTenantQuery));
    }

    /**
    * 获取sys_tenant详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(sysTenantService.getInfoById(id));
    }

    /**
    * 新增sys_tenant
    */
    @Log(title = "sys_tenant管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysTenant sysTenant){
        return toAjax(sysTenantService.saveSysTenant(sysTenant));
    }

    /**
    * 修改sys_tenant
    */
    @Log(title = "sys_tenant管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysTenant sysTenant){
        return toAjax(sysTenantService.updateSysTenant(sysTenant));
    }


    /**
     * 停用sys_tenant
     */
    @Log(title = "sys_tenant管理", businessType = BusinessType.DELETE)
    @GetMapping ("/stop/{ids}")
    public AjaxResult stop(@PathVariable("ids") String[] ids){
        for (int i = 0; i < ids.length; i++) {
            SysTenant sysTenant1 = new SysTenant();
            sysTenant1.setTenantId(ids[i]);
            sysTenant1.setTenantState("停用");
            sysTenantService.updateSysTenant(sysTenant1);
        }

        return AjaxResult.success("已停用");

    }

    /**
    * 删除sys_tenant
    */
    @Log(title = "sys_tenant管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(sysTenantService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 导出租户表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<SysTenant> util = new ExcelUtil<SysTenant>(SysTenant.class);
        util.importTemplateExcel(response, "租户表");
    }

    /**
     * 导出租户BY ID
     */
    @PostMapping(value = "/exportById",consumes = "application/json")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {

        List<SysTenant>  list= sysTenantService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<SysTenant> util = new ExcelUtil<SysTenant>(SysTenant.class);
        util.exportExcel(response, list, "租户表");
    }



    /**
     * 导入租户表
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<SysTenant> util = new ExcelUtil<SysTenant>(SysTenant.class);
        List<SysTenant> sysTenantList = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = sysTenantService.importSysTenant(sysTenantList, updateSupport, operName);

        return AjaxResult.success("message");
    }
}
