package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.AircraftQuery;
import com.skydss.manage.entity.Aircraft;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 航空器
 *
 * @author yjh 
 * @since 2024-08-12
 */
public interface IAircraftService extends IService<Aircraft> {

    IPage<Aircraft> getAircraftsPage(AircraftQuery query);

    Aircraft getInfoById(String id);

    int saveAircraft(Aircraft aircraft);

    int updateAircraft(Aircraft aircraft);

    /**
     * 根据SN码查询航空器信息
     */
    Aircraft getInfoBySn(String sn);

}