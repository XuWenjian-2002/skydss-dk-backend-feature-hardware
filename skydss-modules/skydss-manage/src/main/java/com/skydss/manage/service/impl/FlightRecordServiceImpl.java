package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.manage.entity.Aircraft;
import com.skydss.manage.entity.FlightRecord;
import com.skydss.manage.query.FlightRecordQuery;
import com.skydss.manage.mapper.FlightRecordMapper;
import com.skydss.manage.service.IFlightRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 飞行记录
 *
 * @author yjh 
 * @since 2024-09-02
 */
@Service
public class FlightRecordServiceImpl extends ServiceImpl<FlightRecordMapper, FlightRecord> implements IFlightRecordService {

    @Autowired
    private FlightRecordMapper flightRecordMapper;

    @Override
    public IPage<FlightRecord> getFlightRecordsPage(FlightRecordQuery query) {
        IPage<FlightRecord> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<FlightRecord> queryWrapper = new LambdaQueryWrapper<>();
        IPage<FlightRecord> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public FlightRecord getInfoById(String id) {
        FlightRecord flightRecord = flightRecordMapper.selectById(id);
        return flightRecord;
    }

    @Override
    public int saveFlightRecord(FlightRecord flightRecord) {
        int rows = flightRecordMapper.insert(flightRecord);
        return rows;
    }

    @Override
    public int updateFlightRecord(FlightRecord flightRecord) {
        UpdateWrapper<FlightRecord> updateWrapper = new UpdateWrapper<>();
        int rows = flightRecordMapper.updateById(flightRecord);
        return rows;
    }

    @Override
    public List<FlightRecord> getInfoByPlanId(String flightPlanId) {

        MPJLambdaWrapper<FlightRecord> mpjBaseJoin = new MPJLambdaWrapper<FlightRecord>()
                .selectAll(FlightRecord.class)
                .selectAs(Aircraft::getName, FlightRecord::getAircraftName)
                .leftJoin(Aircraft.class, Aircraft::getId, FlightRecord::getAircraftId)
                .eq(FlightRecord::getFlightPlanId, flightPlanId);

        List<FlightRecord> flightRecords = flightRecordMapper.selectJoinList(FlightRecord.class, mpjBaseJoin);

        return flightRecords;
    }

}