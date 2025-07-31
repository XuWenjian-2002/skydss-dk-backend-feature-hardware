package com.skydss.module.skydssdatacenter.airspace.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.airspace.entity.AirspaceRouteEntity;
import com.skydss.module.skydssdatacenter.airspace.query.AirspaceRouteQuery;


import java.util.List;

/**
 * 空域信息_航线
 *
 * @author YLP yanliping@skydsss.com
 * @since 1.0.0 2024-08-30
 */
public interface AirspaceRouteService extends IService<AirspaceRouteEntity> {

    IPage<AirspaceRouteEntity> getAirspaceRoutesPage(AirspaceRouteQuery query);

    List<AirspaceRouteEntity> getAirspaceRoutesList(AirspaceRouteQuery query);

    AirspaceRouteEntity getInfoById(String id);

    int saveAirspaceRoute(AirspaceRouteEntity airspaceRoute);

    int updateAirspaceRoute(AirspaceRouteEntity airspaceRoute);

    String importAirspaceRoute(List<AirspaceRouteEntity> list, boolean updateSupport, String operName);

}