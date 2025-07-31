package com.skydss.module.skydssdatacenter.cargo.controller;

import com.skydss.common.core.utils.poi.ExcelUtil;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.query.AircraftQuery;
import com.skydss.module.skydssdatacenter.cargo.entity.CargoEntity;
import com.skydss.module.skydssdatacenter.cargo.query.CargoQuery;
import com.skydss.module.skydssdatacenter.cargo.service.CargoService;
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
* 货物
*
* @author YLP
* @since 1.0.0 2024-08-28
*/
@RestController
@RequestMapping("/cargo")
@Tag(name="货物")
@AllArgsConstructor
public class CargoController extends BaseController {
    @Autowired
    private CargoService cargoService;

    /**
     * 查询货物列表
     */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody CargoQuery query ){
        return success(cargoService.getCargosPage(query));
    }

    /**
     * 获取货物详细信息
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(cargoService.getInfoById(id));
    }

    /**
     * 新增货物
     */
    @Log(title = "货物管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CargoEntity entity){
        return toAjax(cargoService.saveCargo(entity));
    }

    /**
     * 修改货物
     */
    @Log(title = "货物管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CargoEntity entity){
        return toAjax(cargoService.updateCargo(entity));
    }

    /**
     * 删除货物
     */
    @Log(title = "货物管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(cargoService.removeBatchByIds(Arrays.asList(ids)));
    }


    /**
     * 导出货物
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response,  CargoQuery query)
    {
        List<CargoEntity>  list= cargoService.getCargosList(query);
        ExcelUtil<CargoEntity> util = new ExcelUtil<CargoEntity>(CargoEntity.class);
        util.exportExcel(response, list, "货物表");
    }


    /**
     * 导出货物
     */
    @PostMapping("/exportById")
    public void exportById(HttpServletResponse response,  @RequestBody List<String> ids)
    {
        List<CargoEntity>  list= cargoService.getBaseMapper().selectBatchIds(ids);
        ExcelUtil<CargoEntity> util = new ExcelUtil<CargoEntity>(CargoEntity.class);
        util.exportExcel(response, list, "货物表");
    }

    /**
     * 导入货物
     */
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<CargoEntity> util = new ExcelUtil<CargoEntity>(CargoEntity.class);
        List<CargoEntity> list = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        int message = cargoService.importCargo(list, updateSupport, operName);

        return success(message);
    }

    /**
     * 导出表模板
     */

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<CargoEntity> util = new ExcelUtil<CargoEntity>(CargoEntity.class);
        util.importTemplateExcel(response, "货物表");
    }
}