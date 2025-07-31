package com.skydss.module.skydssdatacenter.aircraft.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.entity.AircraftModel;
import com.skydss.module.skydssdatacenter.aircraft.query.AircraftModelQuery;

import java.util.List;


/**
 * 航空器机型
 *
 * @author yjh 
 * @since 2024-08-12
 */
public interface IAircraftModelService extends IService<AircraftModel> {

    IPage<AircraftModel> getAircraftModelsPage(AircraftModelQuery query);

    List<AircraftModel> getAircraftModelsList(AircraftModelQuery query);

    AircraftModel getInfoById(String id);

    int saveAircraftModel(AircraftModel aircraftModel);

    int updateAircraftModel(AircraftModel aircraftModel);

    int importAircraftModel(List<AircraftModel> list, boolean updateSupport, String operName);

    List<SelectDTO> getSelectDTO();


}