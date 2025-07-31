package com.skydss.dataaccessplatform.flision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.dataaccessplatform.flision.dto.FlisionDroneQuery;
import com.skydss.dataaccessplatform.flision.entity.FlisionDrone;

import java.util.List;

/**
 * 1
 *
 * @author yjh 
 * @since 2024-11-20
 */
public interface IFlisionDroneService extends IService<FlisionDrone> {

      List<FlisionDrone> getFlisionDronesPage(FlisionDroneQuery query);


}