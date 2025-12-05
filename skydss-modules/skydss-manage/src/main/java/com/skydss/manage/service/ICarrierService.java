package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.CarrierQuery;
import com.skydss.manage.entity.Carrier;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 载具表
 *
 * @author yjh 
 * @since 2024-08-26
 */
public interface ICarrierService extends IService<Carrier> {

    IPage<Carrier> getCarriersPage(CarrierQuery query);

    Carrier getInfoById(String id);

    int saveCarrier(Carrier carrier);

    int updateCarrier(Carrier carrier);
}