package com.skydss.module.skydssdatacenter.device.service;



import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import com.skydss.module.skydssdatacenter.device.entity.CarrierEntity;
import com.skydss.module.skydssdatacenter.device.query.CarrierQuery;

import java.util.List;

/**
 * 载具表
 *
 * @author YLP
 * @since 1.0.0 2024-08-29
 */
public interface CarrierService extends IService<CarrierEntity> {

    IPage<CarrierEntity> getCarriersPage(CarrierQuery query);

    List<CarrierEntity> getCarriersList(CarrierQuery query);

    CarrierEntity getInfoById(String id);

    int saveCarrier(CarrierEntity entity);

    int updateCarrier(CarrierEntity entity);

    int importCarrier(List<CarrierEntity> list,boolean updateSupport, String operName);

}