package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.manage.entity.Aircraft;
import com.skydss.manage.entity.AircraftModel;
import com.skydss.manage.entity.AircraftOperator;
import com.skydss.manage.mapper.AircraftMapper;
import com.skydss.manage.mapper.AircraftModelMapper;
import com.skydss.manage.mapper.AircraftOperatorMapper;
import com.skydss.manage.query.AircraftQuery;
import com.skydss.manage.service.IAircraftModelService;
import com.skydss.manage.service.IAircraftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.bouncycastle.asn1.x500.style.RFC4519Style.sn;

/**
 * 航空器
 *
 * @author yjh 
 * @since 2024-08-12
 */
@Service
public class AircraftServiceImpl extends ServiceImpl<AircraftMapper, Aircraft> implements IAircraftService {

    @Autowired
    private AircraftMapper aircraftMapper;

    @Autowired
    private AircraftModelMapper aircraftModelMapper;

    @Autowired
    private IAircraftModelService aircraftModelService;

    @Autowired
    private AircraftOperatorMapper aircraftOperatorMapper;

    @Autowired
    private DjiRedisService djiRedisService;

    @Override
    @Transactional(readOnly = true)
    public IPage<Aircraft> getAircraftsPage(AircraftQuery query) {
        IPage<Aircraft> page = new Page<>(query.getPage(), query.getSize());

        MPJLambdaWrapper<Aircraft> mpjBaseJoin = new MPJLambdaWrapper<Aircraft>()
                .selectAll(Aircraft.class)
                .selectAssociation(AircraftModel.class, Aircraft::getAircraftModel)
                .leftJoin(AircraftModel.class, AircraftModel::getId, Aircraft::getModelId)
                .selectAssociation(AircraftOperator.class, Aircraft::getAircraftOperator)
                .leftJoin(AircraftOperator.class, AircraftOperator::getId, Aircraft::getOperatorId);


        if (StringUtils.isNotBlank(query.getModelName())) {
            mpjBaseJoin.like(AircraftModel::getName, query.getModelName());
        }
        if (StringUtils.isNotBlank(query.getModelId())) {
            mpjBaseJoin.eq(AircraftModel::getId, query.getModelId());
        }
        if (StringUtils.isNotBlank(query.getName())) {
            mpjBaseJoin.like(Aircraft::getName, query.getName());
        }

        if (query.getIsModelEnable() != null) {
            mpjBaseJoin.eq(AircraftModel::getIsEnable, query.getIsModelEnable());
        }
        if (query.getIsEnable() != null) {
            mpjBaseJoin.eq(Aircraft::getIsEnable, query.getIsEnable());
        }

        // 按创建时间升序排序
        mpjBaseJoin.orderByDesc(Aircraft::getCreateTime);
        // 按名称升序排序
        mpjBaseJoin.orderByAsc(Aircraft::getName);
        IPage<Aircraft> aircraftIPage = aircraftMapper.selectJoinPage(page, Aircraft.class, mpjBaseJoin);

//        IPage<Aircraft> aircraftIPage = aircraftMapper.selectPage(page, new UpdateWrapper<>());

        List<Aircraft> aircrafts = aircraftIPage.getRecords();
        for (Aircraft aircraft : aircrafts) {
            setIsOnline(aircraft);
        }

        return aircraftIPage;
    }

    @Override
    public Aircraft getInfoById(String id) {

        MPJLambdaWrapper<Aircraft> mpjBaseJoin = new MPJLambdaWrapper<Aircraft>()
                .selectAll(Aircraft.class)
                .selectAssociation(AircraftModel.class, Aircraft::getAircraftModel)
                .leftJoin(AircraftModel.class, AircraftModel::getId, Aircraft::getModelId)
                .eq(Aircraft::getId, id);

        Aircraft aircraft = aircraftMapper.selectJoinOne(Aircraft.class, mpjBaseJoin);

        setIsOnline(aircraft);

        return aircraft;
    }

    @Override
    public int saveAircraft(Aircraft aircraft) {
        try {
            // 检查飞机SN码是否唯一
            if (isAircraftMsnExists(aircraft.getMsn())) {
                throw new IllegalArgumentException("飞机SN码已存在");
            }
            aircraft.setIsEnable(1);
            int rows = aircraftMapper.insert(aircraft);
            return rows;
        } catch (DuplicateKeyException e) {
            // 处理唯一键冲突
            throw new IllegalArgumentException("飞机SN码已存在", e);
        }
    }

    @Override
    public int updateAircraft(Aircraft aircraft) {

        try {
            // 检查飞机SN码是否唯一
            /*if (isAircraftMsnExists(aircraft.getMsn())) {
                throw new IllegalArgumentException("飞机SN码已存在");
            }*/
            int rows = aircraftMapper.updateById(aircraft);
            return rows;
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("飞机SN码已存在", e);
        }
    }

    @Override
    public Aircraft getInfoBySn(String sn) {
        MPJLambdaWrapper<Aircraft> mpjLambdaWrapper = new MPJLambdaWrapper<Aircraft>()
                .selectAll(Aircraft.class)
                .eq(Aircraft::getMsn, sn);
        Aircraft aircraft = aircraftMapper.selectJoinOne(Aircraft.class, mpjLambdaWrapper);
        return aircraft;
    }

    private boolean isAircraftMsnExists(String msn) {
        // 查询数据库中是否存在相同的msn
        MPJLambdaWrapper<Aircraft> lambdaWrapper = new MPJLambdaWrapper<Aircraft>()
                .eq(Aircraft::getMsn, msn)
                .eq(Aircraft::getDeleted, 0);
        long count = aircraftMapper.selectCount(lambdaWrapper);
        return count > 0;
    }

    private void setIsOnline(Aircraft aircraft) {
        String msn = aircraft.getMsn();
        String key = RedisConst.DEVICE_ONLINE_PREFIX + msn;
        if (djiRedisService.checkExist(key) && djiRedisService.getExpire(key) > 0) {
            aircraft.setIsOnline(1);
        } else {
            aircraft.setIsOnline(0);
        }
    }

}