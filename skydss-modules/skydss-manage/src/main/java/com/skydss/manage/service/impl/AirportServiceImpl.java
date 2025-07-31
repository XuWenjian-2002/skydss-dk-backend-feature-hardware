package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.manage.entity.Airport;
import com.skydss.manage.entity.DeviceMaker;
import com.skydss.manage.mapper.AirportMapper;
import com.skydss.manage.query.AirportQuery;
import com.skydss.manage.service.IAirportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 起降场
 *
 * @author yjh 
 * @since 2024-08-21
 */
@Service
public class AirportServiceImpl extends ServiceImpl<AirportMapper, Airport> implements IAirportService {

    @Autowired
    private AirportMapper airportMapper;

    @Autowired
    private DjiRedisService djiRedisService;

    @Override
    public IPage<Airport> getAirportsPage(AirportQuery query) {
        IPage<Airport> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<Airport> mpjlambdaWrapper = new MPJLambdaWrapper<Airport>()
                .selectAll(Airport.class)
                .selectAssociation(DeviceMaker.class, Airport::getDeviceMaker)
                .leftJoin(DeviceMaker.class, DeviceMaker::getId, Airport::getDeviceMakerId);
        if (StringUtils.isNotEmpty(query.getName())) {
            mpjlambdaWrapper.like(Airport::getName, query.getName());
        }
        // 按创建时间升序排序
        mpjlambdaWrapper.orderByDesc(Airport::getCreateTime);
        // 按名称升序排序
        mpjlambdaWrapper.orderByAsc(Airport::getName);
        IPage airportPage = airportMapper.selectJoinPage(page, Airport.class, mpjlambdaWrapper);

        List<Airport> aircrafts = airportPage.getRecords();
        for (Airport airport : aircrafts) {
            setIsOnline(airport);
        }

        return airportPage;
    }

    @Override
    public Airport getInfoById(String id) {

        MPJLambdaWrapper mpjlambdaWrapper = new MPJLambdaWrapper<>()
                .selectAll(Airport.class)
                .selectAssociation(DeviceMaker.class, Airport::getDeviceMaker)
                .leftJoin(DeviceMaker.class, DeviceMaker::getId, Airport::getDeviceMakerId)
                .eq(Airport::getId, id);
        Airport airport = airportMapper.selectJoinOne(Airport.class, mpjlambdaWrapper);

        setIsOnline(airport);

        return airport;
    }

    @Override
    public int saveAirport(Airport airport) {
        try {
            // 检查机巢SN码是否唯一
            if (isAirportMsnExists(airport.getSn(), null)) {
                throw new IllegalArgumentException("机巢SN码已存在");
            }
            airport.setIsEnable(1);
            int rows = airportMapper.insert(airport);
            return rows;
        } catch (DuplicateKeyException e) {
            // 处理唯一键冲突
            throw new IllegalArgumentException("机巢SN码已存在", e);
        }
    }

    @Override
    public int updateAirport(Airport airport) {
        try {
            // 检查机巢SN码是否唯一
            /*if (isAirportMsnExists(airport.getSn(), airport.getId())) {
                throw new IllegalArgumentException("机巢SN码已存在");
            }*/
            int rows = airportMapper.updateById(airport);
            return rows;
        } catch (DuplicateKeyException e) {
            // 处理唯一键冲突
            throw new IllegalArgumentException("机巢SN码已存在", e);
        }
    }

    @Override
    public Airport getInfoBySn(String sn) {
        MPJLambdaWrapper<Airport> mpjLambdaWrapper = new MPJLambdaWrapper<Airport>()
                .selectAll(Airport.class)
                .eq(Airport::getSn, sn);
        Airport airport = airportMapper.selectOne(mpjLambdaWrapper);
        return airport;
    }

    private boolean isAirportMsnExists(String sn, String id) {
        // 查询数据库中是否存在相同的sn
        MPJLambdaWrapper<Airport> lambdaWrapper = new MPJLambdaWrapper<Airport>()
                .eq(Airport::getSn, sn)
                .eq(Airport::getDeleted, 0);
        if (StringUtils.isNotEmpty(id)) {
            lambdaWrapper.ne(Airport::getId, id);
        }
        long count = airportMapper.selectCount(lambdaWrapper);
        return count > 0;
    }

    private void setIsOnline(Airport airport) {
        String sn = airport.getSn();
        String key = RedisConst.DEVICE_ONLINE_PREFIX + sn;
        if (djiRedisService.checkExist(key) && djiRedisService.getExpire(key) > 0) {
            airport.setIsOnline(1);
        } else {
            airport.setIsOnline(0);
        }
    }

}