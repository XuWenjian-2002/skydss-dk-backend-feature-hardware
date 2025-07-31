package com.skydss.module.skydssdatacenter.device.service.impl;


import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.module.skydssdatacenter.device.entity.CarrierEntity;
import com.skydss.module.skydssdatacenter.device.mapper.CarrierMapper;
import com.skydss.module.skydssdatacenter.device.query.CarrierQuery;
import com.skydss.module.skydssdatacenter.device.service.CarrierService;
import lombok.AllArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 载具表
 *
 * @author YLP
 * @since 1.0.0 2024-08-29
 */
@Service
@AllArgsConstructor
public class CarrierServiceImpl extends ServiceImpl<CarrierMapper, CarrierEntity> implements CarrierService {

    @Autowired
    private CarrierMapper carrierMapper;

    @Override
    public IPage<CarrierEntity> getCarriersPage(CarrierQuery query) {
        IPage<CarrierEntity> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<CarrierEntity > mpjlambdaWrapper = new MPJLambdaWrapper<CarrierEntity >()
                .selectAll(CarrierEntity.class)
                .like(query.getName()!=null, CarrierEntity::getName, query.getName())
                .like(query.getCode()!=null, CarrierEntity::getCode, query.getCode())
                .eq(query.getIsEnable()!=null, CarrierEntity::getIsEnable, query.getIsEnable())
                .eq(query.getLoadCapacity()!=null, CarrierEntity::getLoadCapacity, query.getLoadCapacity())
                .eq(query.getVolume()!=null, CarrierEntity::getVolume, query.getVolume())
                .eq(query.getWeight()!=null, CarrierEntity::getWeight, query.getWeight())
                .eq(query.getCapacity()!=null, CarrierEntity::getCapacity, query.getCapacity());
        IPage<CarrierEntity> page1 = this.page(page, mpjlambdaWrapper);
        return page1;
    }

    @Override
    public List<CarrierEntity> getCarriersList(CarrierQuery query) {
        MPJLambdaWrapper<CarrierEntity > mpjlambdaWrapper = new MPJLambdaWrapper<CarrierEntity >()
                .selectAll(CarrierEntity.class)
                .like(query.getName()!=null, CarrierEntity::getName, query.getName())
                .like(query.getCode()!=null, CarrierEntity::getCode, query.getCode())
                .eq(query.getIsEnable()!=null, CarrierEntity::getIsEnable, query.getIsEnable())
                .eq(query.getLoadCapacity()!=null, CarrierEntity::getLoadCapacity, query.getLoadCapacity())
                .eq(query.getVolume()!=null, CarrierEntity::getVolume, query.getVolume())
                .eq(query.getWeight()!=null, CarrierEntity::getWeight, query.getWeight())
                .eq(query.getCapacity()!=null, CarrierEntity::getCapacity, query.getCapacity());
        List<CarrierEntity> list = carrierMapper.selectList(mpjlambdaWrapper);
        return list;
    }

    @Override
    public CarrierEntity getInfoById(String id) {
        if (id != null) {
            CarrierEntity carrierEntity =carrierMapper.selectById(id);
            return carrierEntity;
        }
        return null;
    }

    @Override
    public int saveCarrier(CarrierEntity entity) {
        if (entity != null) {
            int rows = carrierMapper.insert(entity);
            return rows;
        }
        return 0;
    }

    @Override
    public int updateCarrier(CarrierEntity entity) {
        int rows = carrierMapper.updateById(entity);
        return rows;
    }

    @Override
    public int importCarrier(List<CarrierEntity> list, boolean updateSupport, String operName) {
        int successNum = 0;
        if (CollectionUtils.isNotEmpty(list)) {
            for (CarrierEntity entity : list) {
                successNum= carrierMapper.insert(entity);
                successNum++;
            }
        }
        return successNum;
    }
}