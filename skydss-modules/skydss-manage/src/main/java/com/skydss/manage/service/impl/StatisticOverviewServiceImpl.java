package com.skydss.manage.service.impl;

import com.skydss.manage.dto.StatisticOverview;
import com.skydss.manage.query.StatisticOverviewQuery;
import com.skydss.manage.service.StatisticOverviewService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class StatisticOverviewServiceImpl implements StatisticOverviewService {

    @Override
    public StatisticOverview getStatisticOverviewByTimeRange(StatisticOverviewQuery statisticOverviewQuery) {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDateTime;

        StatisticOverview statisticOverview = new StatisticOverview();

        switch (statisticOverviewQuery.getTimeRange()) {
            case ONE_DAY:
                startDateTime = now.minusDays(30).withHour(0).withMinute(0).withSecond(0);

                statisticOverview.setDemandTimes(10);
                statisticOverview.setMissionTimes(24);
                statisticOverview.setPlanTimes(23);
                statisticOverview.setInspectionTimes(412);
                statisticOverview.setTotalFlightSorties(1822);
                statisticOverview.setTotalDistance(1122);

                break;
            case SEVEN_DAYS:
                startDateTime = now.minusDays(30).withHour(0).withMinute(0).withSecond(0);

                statisticOverview.setDemandTimes(80);
                statisticOverview.setMissionTimes(190);
                statisticOverview.setPlanTimes(150);
                statisticOverview.setInspectionTimes(2900);
                statisticOverview.setTotalFlightSorties(1325);
                statisticOverview.setTotalDistance(8450);

                break;
            case THIRTY_DAYS:
                startDateTime = now.minusDays(30).withHour(0).withMinute(0).withSecond(0);

                statisticOverview.setDemandTimes(350);
                statisticOverview.setMissionTimes(760);
                statisticOverview.setPlanTimes(310);
                statisticOverview.setInspectionTimes(11250);
                statisticOverview.setTotalFlightSorties(6851);
                statisticOverview.setTotalDistance(23560);

                break;
            default:
                throw new IllegalArgumentException("Invalid time range");
        }

        return statisticOverview;

    }

}
