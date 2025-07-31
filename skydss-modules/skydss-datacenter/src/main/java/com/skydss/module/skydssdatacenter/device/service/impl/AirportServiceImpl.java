package com.skydss.module.skydssdatacenter.device.service.impl;


import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.module.skydssdatacenter.cargo.entity.CargoEntity;
import com.skydss.module.skydssdatacenter.device.entity.AirportEntity;
import com.skydss.module.skydssdatacenter.device.mapper.AirportMapper;
import com.skydss.module.skydssdatacenter.device.query.AirportQuery;
import com.skydss.module.skydssdatacenter.device.service.AirportService;
import lombok.AllArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 起降场
 *
 * @author YLP
 * @since 1.0.0 2024-08-29
 */
@Service
@AllArgsConstructor
public class AirportServiceImpl extends ServiceImpl<AirportMapper, AirportEntity> implements AirportService {

    @Autowired
    private AirportMapper airportMapper;

    @Override
    public IPage<AirportEntity> getAirportsPage(AirportQuery query) {
        IPage<AirportEntity> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<AirportEntity> mpjlambdaWrapper = new MPJLambdaWrapper<AirportEntity >()
                .selectAll(AirportEntity.class)
                .like(query.getName()!=null, AirportEntity::getName, query.getName())
                .like(query.getCode()!=null, AirportEntity::getCode, query.getCode())
                .like(query.getPhone()!=null, AirportEntity::getPhone, query.getPhone())
                .like(query.getTypeCode()!=null, AirportEntity::getTypeCode, query.getTypeCode())
                .like(query.getDeviceMakerId()!=null, AirportEntity::getDeviceMakerId, query.getDeviceMakerId())
                .like(query.getSn()!=null, AirportEntity::getSn, query.getSn())
                .eq(query.getAirportOwner()!=null, AirportEntity::getAirportOwner, query.getAirportOwner());
        IPage<AirportEntity> page1 = this.page(page, mpjlambdaWrapper);
        return page1;
    }

    @Override
    public List<AirportEntity> getAirportsList(AirportQuery query) {
        MPJLambdaWrapper<AirportEntity> mpjlambdaWrapper = new MPJLambdaWrapper<AirportEntity >()
                .selectAll(AirportEntity.class)
                .like(query.getName()!=null, AirportEntity::getName, query.getName())
                .like(query.getCode()!=null, AirportEntity::getCode, query.getCode())
                .like(query.getPhone()!=null, AirportEntity::getPhone, query.getPhone())
                .like(query.getTypeCode()!=null, AirportEntity::getTypeCode, query.getTypeCode())
                .like(query.getDeviceMakerId()!=null, AirportEntity::getDeviceMakerId, query.getDeviceMakerId())
                .like(query.getSn()!=null, AirportEntity::getSn, query.getSn())
                .eq(query.getAirportOwner()!=null, AirportEntity::getAirportOwner, query.getAirportOwner());
        List<AirportEntity> list = airportMapper.selectList(mpjlambdaWrapper);
        return list;
    }

    @Override
    public AirportEntity getInfoById(String id) {
        if (id != null) {
            AirportEntity airportEntity = airportMapper.selectById(id);
            return airportEntity;
        }
        return null;
    }

    @Override
    public int saveAirport(AirportEntity entity) {
        int rows = airportMapper.insert(entity);
        return rows;
    }

    @Override
    public int updateAirport(AirportEntity entity) {
        int rows = airportMapper.updateById(entity);
        return rows;
    }

    @Override
    public int importAirport(List<AirportEntity> list, boolean updateSupport, String operName) {
        int successNum = 0;
        if (CollectionUtils.isNotEmpty(list)) {
            for (AirportEntity entity : list) {
                successNum= airportMapper.insert(entity);
                successNum++;
            }
        }
        System.out.println(successNum);
        return successNum;
    }
}