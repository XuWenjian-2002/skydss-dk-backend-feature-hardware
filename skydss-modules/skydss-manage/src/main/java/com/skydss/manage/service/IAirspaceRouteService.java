package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.AirspaceRouteQuery;
import com.skydss.manage.entity.AirspaceRoute;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 航道
 *
 * @author yjh 
 * @since 2024-11-26
 */
public interface IAirspaceRouteService extends IService<AirspaceRoute> {

    IPage<AirspaceRoute> getAirspaceRoutesPage(AirspaceRouteQuery query);

    AirspaceRoute getInfoById(String id);

    int saveAirspaceRoute(AirspaceRoute airspaceRoute);

    String getSaveAirspaceRoute(AirspaceRoute airspaceRoute);

    int updateAirspaceRoute(AirspaceRoute airspaceRoute);
}