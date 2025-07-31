package com.skydss.manage.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.manage.query.StatisticOverviewQuery;
import com.skydss.manage.service.StatisticOverviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计概览数据
 *
 * @author yjh
 * @since 2024-09-19
 */
@RestController
@RequestMapping("/statistic/overview")
public class StatisticOverviewController extends BaseController {

    @Autowired
    StatisticOverviewService statisticOverviewService;

    /**
     * 根据时间范围查询统计概览
     */
    @PostMapping("/byTimeRange")
    public AjaxResult getStatisticOverviewByTimeRange(@RequestBody StatisticOverviewQuery statisticOverviewQuery) {
        return success(statisticOverviewService.getStatisticOverviewByTimeRange(statisticOverviewQuery));
    }

}
