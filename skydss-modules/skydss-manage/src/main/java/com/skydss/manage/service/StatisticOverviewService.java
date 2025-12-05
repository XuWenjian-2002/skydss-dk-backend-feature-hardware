package com.skydss.manage.service;

import com.skydss.manage.dto.StatisticOverview;
import com.skydss.manage.query.StatisticOverviewQuery;

public interface StatisticOverviewService {

    StatisticOverview getStatisticOverviewByTimeRange(StatisticOverviewQuery statisticOverviewQuery);
}
