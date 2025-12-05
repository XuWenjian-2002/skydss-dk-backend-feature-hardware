package com.skydss.flightservice.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.flightservice.domain.enums.TimeRangeEnum;
import com.skydss.flightservice.service.IStatisticOverviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 统计概览数据
 *
 * @author yjh
 * @since 2025-08-18
 */
@RestController
@Tag(name = "统计概览管理", description = "提供统计概览管理接口")
public class StatisticOverviewController extends BaseController {

    @Autowired
    IStatisticOverviewService IStatisticOverviewService;

    @Operation(summary = "根据时间范围查询统计概览")
    @Log(title = "统计概览管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @GetMapping("/statistic/overview/queryByTimeRange")
    public AjaxResult getStatisticOverviewByTimeRange(@RequestParam TimeRangeEnum rangeType) {
        return AjaxResult.success(IStatisticOverviewService.getStatisticOverviewByTimeRange(rangeType));
    }

}
