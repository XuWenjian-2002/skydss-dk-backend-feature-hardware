package com.skydss.module.skydssdatacenter.device.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;

import com.skydss.module.skydssdatacenter.device.entity.AirportEntity;
import com.skydss.module.skydssdatacenter.device.query.AirportQuery;
import com.skydss.module.skydssdatacenter.device.service.AirportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
* 起降场
*
* @author YLP
* @since 1.0.0 2024-08-29
*/
@RestController
@RequestMapping("/airport")
@Tag(name="起降场")
@AllArgsConstructor
public class AirportController extends BaseController {
    private final AirportService airportService;


    /**
     * 查询载具列表
     */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AirportQuery query ){
        return success(airportService.getAirportsPage(query));
    }

    /**
     * 获取载具详细信息
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(airportService.getInfoById(id));
    }

    /**
     * 新增载具
     */
    @Log(title = "载具管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AirportEntity entity){
        return toAjax(airportService.saveAirport(entity));
    }

    /**
     * 修改载具
     */
    @Log(title = "载具管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AirportEntity entity){
        return toAjax(airportService.updateAirport(entity));
    }

    /**
     * 删除载具
     */
    @Log(title = "载具管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(airportService.removeBatchByIds(Arrays.asList(ids)));
    }


    /**
     * 导出载具
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, AirportQuery query)
    {
        List<AirportEntity>  list= airportService.getAirportsList(query);
        ExcelUtil<AirportEntity> util = new ExcelUtil<AirportEntity>(AirportEntity.class);
        util.exportExcel(response, list, "载具表");
    }

    /**
     * 导出载具
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response,@RequestBody List<String> ids)
    {
        List<AirportEntity>  list= airportService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<AirportEntity> util = new ExcelUtil<AirportEntity>(AirportEntity.class);
        util.exportExcel(response, list, "载具表");
    }

    /**
     * 导入载具
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<AirportEntity> util = new ExcelUtil<AirportEntity>(AirportEntity.class);
        List<AirportEntity> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        int message = airportService.importAirport(list, updateSupport, operName);

        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<AirportEntity> util = new ExcelUtil<AirportEntity>(AirportEntity.class);
        util.importTemplateExcel(response, "载具表");
    }
}