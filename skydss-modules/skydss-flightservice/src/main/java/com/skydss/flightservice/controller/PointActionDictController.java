package com.skydss.flightservice.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.flightservice.domain.vo.PointActionDictVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.flightservice.service.IPointActionDictService;
import com.skydss.common.core.web.controller.BaseController;

import java.util.List;

/**
* @author yjh
* @date 2025-07-04
*/
@RestController
@Tag(name = "航点动作字典管理", description = "提供航点动作字典增删改查接口")
public class PointActionDictController extends BaseController{

    @Autowired
    private IPointActionDictService pointActionDictService;

    @Operation(summary = "查询所有航点动作字典")
    @Log(title = "航点动作字典管理", businessType = BusinessType.OTHER)
    @GetMapping("/pointActionDict/list")
    public AjaxResult list(){
        List<PointActionDictVO> list = pointActionDictService.listAll();
        return success(list);
    }

}
