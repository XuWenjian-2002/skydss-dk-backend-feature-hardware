package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.manage.entity.Carrier;
import com.skydss.manage.query.CarrierQuery;
import com.skydss.manage.service.ICarrierService;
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
* 载具表 前端控制器
*
* @author yjh
* @date 2024-08-26
*/
@RestController
@RequestMapping("/carrier")
public class CarrierController extends BaseController{

    @Autowired
    private ICarrierService carrierService;

    /**
    * 查询载具列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody CarrierQuery carrierQuery){
        return success(carrierService.getCarriersPage(carrierQuery));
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
    public AjaxResult add(@RequestBody Carrier carrier){
        return toAjax(carrierService.saveCarrier(carrier));
    }

    /**
    * 修改载具
    */
    @Log(title = "载具管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Carrier carrier){
        return toAjax(carrierService.updateCarrier(carrier));
    }

    /**
    * 删除载具
    */
    @Log(title = "载具管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(carrierService.removeBatchByIds(Arrays.asList(ids)));
    }
}
