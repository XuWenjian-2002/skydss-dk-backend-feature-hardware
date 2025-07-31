package com.skydss.module.skydssdatacenter.cargo.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.cargo.entity.CargoCategoryEntity;
import com.skydss.module.skydssdatacenter.cargo.query.CargoCategoryQuery;
import com.skydss.module.skydssdatacenter.cargo.service.CargoCategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 货物分类
*
* @author YLP
* @since 1.0.0 2024-08-28
*/
@RestController
@RequestMapping("/cargoCategory")
@Tag(name="货物分类")
@AllArgsConstructor
public class CargoCategoryController extends BaseController {
    @Autowired
    private CargoCategoryService cargoCategoryService;
    /**
     * 查询货物分类列表
     */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody CargoCategoryQuery query){
        return success(cargoCategoryService.getCargoCategorysPage(query));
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
    public AjaxResult add(@RequestBody CargoCategoryEntity cargoCategory){
        return toAjax(cargoCategoryService.saveCargoCategory(cargoCategory));
    }

    /**
     * 修改货物分类
     */
    @Log(title = "货物分类管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CargoCategoryEntity cargoCategory){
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


    /**
     * 导出货物分类
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, CargoCategoryQuery query)
    {
        List<CargoCategoryEntity >  list= cargoCategoryService.getCargoCategorysList(query);
        ExcelUtil<CargoCategoryEntity > util = new ExcelUtil<CargoCategoryEntity >(CargoCategoryEntity .class);
        util.exportExcel(response, list, "货物分类表");
    }

    /**
     * 导出货物分类
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<CargoCategoryEntity >  list= cargoCategoryService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<CargoCategoryEntity > util = new ExcelUtil<CargoCategoryEntity >(CargoCategoryEntity .class);
        util.exportExcel(response, list, "货物分类表");
    }


    /**
     * 导入货物分类
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<CargoCategoryEntity > util = new ExcelUtil<CargoCategoryEntity >(CargoCategoryEntity .class);
        List<CargoCategoryEntity > list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        int message = cargoCategoryService.importCargoCategory(list, updateSupport, operName);

        return AjaxResult.success(message);
    }

    /**
     * 导出货物分类表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<CargoCategoryEntity > util = new ExcelUtil<CargoCategoryEntity >(CargoCategoryEntity .class);
        util.importTemplateExcel(response, "货物分类表");
    }
}