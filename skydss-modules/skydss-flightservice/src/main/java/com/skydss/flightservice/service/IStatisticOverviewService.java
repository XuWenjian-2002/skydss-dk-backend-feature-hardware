package com.skydss.flightservice.service;

import com.skydss.flightservice.domain.enums.TimeRangeEnum;
import com.skydss.flightservice.domain.vo.StatisticOverviewVO;

public interface IStatisticOverviewService {

    StatisticOverviewVO getStatisticOverviewByTimeRange(TimeRangeEnum rangeType);
}
