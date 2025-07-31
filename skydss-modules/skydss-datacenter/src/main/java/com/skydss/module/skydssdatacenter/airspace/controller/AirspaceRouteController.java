package com.skydss.module.skydssdatacenter.airspace.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.airspace.entity.AirspaceRouteEntity;
import com.skydss.module.skydssdatacenter.airspace.query.AirspaceRouteQuery;
import com.skydss.module.skydssdatacenter.airspace.service.AirspaceRouteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 *
* 空域信息_航线
*
* @author YLP yanliping@skydsss.com
* @since 1.0.0 2024-08-30
*/



@RestController
@RequestMapping("/airspace_route")
@Tag(name="空域信息_航线")
@AllArgsConstructor
public class AirspaceRouteController extends BaseController {
    private final AirspaceRouteService airspaceRouteService;


    /**
     * 查询航线信息列表
     */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AirspaceRouteQuery query ){
        return success(airspaceRouteService.getAirspaceRoutesPage(query));
    }

    /**
     * 获取航线信息详细信息
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(airspaceRouteService.getInfoById(id));
    }

    /**
     * 新增航线信息
     */
    @Log(title = "航线信息管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AirspaceRouteEntity entity){
        return toAjax(airspaceRouteService.saveAirspaceRoute(entity));
    }

    /**
     * 修改航线信息
     */
    @Log(title = "航线信息管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AirspaceRouteEntity entity){
        return toAjax(airspaceRouteService.updateAirspaceRoute(entity));
    }

    /**
     * 删除航线信息
     */
    @Log(title = "航线信息管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(airspaceRouteService.removeBatchByIds(Arrays.asList(ids)));
    }


    /**
     * 导出航线信息
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, AirspaceRouteQuery query)
    {
        List<AirspaceRouteEntity>  list= airspaceRouteService.getAirspaceRoutesList(query);
        ExcelUtil<AirspaceRouteEntity> util = new ExcelUtil<AirspaceRouteEntity>(AirspaceRouteEntity.class);
        util.exportExcel(response, list, "航线信息表");
    }

    /**
     * 导出航线信息
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response, @RequestBody List<String> ids)
    {
        List<AirspaceRouteEntity>  list= airspaceRouteService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<AirspaceRouteEntity> util = new ExcelUtil<AirspaceRouteEntity>(AirspaceRouteEntity.class);
        util.exportExcel(response, list, "航线信息表");
    }

    /**
     * 导入航线信息
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<AirspaceRouteEntity> util = new ExcelUtil<AirspaceRouteEntity>(AirspaceRouteEntity.class);
        List<AirspaceRouteEntity> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = airspaceRouteService.importAirspaceRoute(list, updateSupport, operName);

        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<AirspaceRouteEntity> util = new ExcelUtil<AirspaceRouteEntity>(AirspaceRouteEntity.class);
        util.importTemplateExcel(response, "航线信息表");
    }

}