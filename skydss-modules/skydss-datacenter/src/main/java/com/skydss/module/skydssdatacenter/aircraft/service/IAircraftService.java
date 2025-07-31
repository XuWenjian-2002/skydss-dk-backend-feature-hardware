package com.skydss.module.skydssdatacenter.aircraft.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.aircraft.dto.AircraftDTO;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.query.AircraftQuery;

import java.util.List;


/**
 * 航空器
 *
 * @author yjh 
 * @since 2024-08-12
 */
public interface IAircraftService extends IService<Aircraft> {

    //数据中心
    IPage<Aircraft> getAircraftsPage(AircraftQuery query);

    //运营管理平台
    IPage<Aircraft> getAircraftsPageByNewQuery(AircraftQuery query);

    //运营管理平台
    List<Aircraft> getInfoByIdS(String[] id);

    //运营管理平台
    IPage<Aircraft> getInfoByIdSPage(String[] id,AircraftQuery query);


    List<Aircraft> getAircraftsList(AircraftQuery query);

    Aircraft getInfoById(String id);

    int saveAircraft(Aircraft aircraft);

    int updateAircraft(Aircraft aircraft);

    String importAircraft(List<Aircraft> aircraftList,boolean updateSupport, String operName);



}