package com.skydss.module.skydssdatacenter.device.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;

import com.skydss.module.skydssdatacenter.device.entity.CarrierEntity;
import com.skydss.module.skydssdatacenter.device.query.CarrierQuery;
import com.skydss.module.skydssdatacenter.device.service.CarrierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 载具表
*
* @author YLP
* @since 1.0.0 2024-08-29
*/
@RestController
@RequestMapping("/carrier")
@Tag(name="载具表")
@AllArgsConstructor
public class CarrierController extends BaseController {
    private final CarrierService carrierService;


    /**
     * 查询载具列表
     */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody CarrierQuery query ){
        return success(carrierService.getCarriersPage(query));
    }

    /**
     * 获取载具详细信息
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(carrierService.getInfoById(id));
    }

    /**
     * 新增载具
     */
    @Log(title = "载具管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CarrierEntity entity){
        return toAjax(carrierService.saveCarrier(entity));
    }

    /**
     * 修改载具
     */
    @Log(title = "载具管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CarrierEntity entity){
        return toAjax(carrierService.updateCarrier(entity));
    }

    /**
     * 删除载具
     */
    @Log(title = "载具管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(carrierService.removeBatchByIds(Arrays.asList(ids)));
    }


    /**
     * 导出载具
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, CarrierQuery query)
    {
        List<CarrierEntity>  list= carrierService.getCarriersList(query);
        ExcelUtil<CarrierEntity> util = new ExcelUtil<CarrierEntity>(CarrierEntity.class);
        util.exportExcel(response, list, "载具表");
    }

    /**
     * 导出载具ID
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<CarrierEntity>  list= carrierService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<CarrierEntity> util = new ExcelUtil<CarrierEntity>(CarrierEntity.class);
        util.exportExcel(response, list, "载具表");
    }

    /**
     * 导入载具
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<CarrierEntity> util = new ExcelUtil<CarrierEntity>(CarrierEntity.class);
        List<CarrierEntity> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        int message = carrierService.importCarrier(list, updateSupport, operName);

        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<CarrierEntity> util = new ExcelUtil<CarrierEntity>(CarrierEntity.class);
        util.importTemplateExcel(response, "载具表");
    }

}