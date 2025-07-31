package com.skydss.module.skydssdatacenter.flight.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.exception.ServiceException;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.flight.entity.FlightData;
import com.skydss.module.skydssdatacenter.flight.mapper.FlightDataMapper;
import com.skydss.module.skydssdatacenter.flight.query.FlightDataQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 飞行数据表
 *
 * @author YLP
 * @since 2024-09-03
 */
@Service
public class FlightDataServiceImpl extends ServiceImpl<FlightDataMapper, FlightData> implements IFlightDataService {

    @Autowired
    private FlightDataMapper flightDataMapper;

    @Override
    public IPage<FlightData> getFlightDatasPage(FlightDataQuery query) {
        IPage<FlightData> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<FlightData> queryWrapper = new MPJLambdaWrapper<FlightData>()
                .selectAll(FlightData.class)
                .like( query.getFlightName()!=null, FlightData::getFlightName, query.getFlightName());
        IPage<FlightData> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public FlightData getInfoById(String id) {
        FlightData flightData = flightDataMapper.selectById(id);
        return flightData;
    }

    @Override
    public int saveFlightData(FlightData flightData) {
        int rows = flightDataMapper.insert(flightData);
        return rows;
    }

    @Override
    public int updateFlightData(FlightData flightData) {
        UpdateWrapper<FlightData> updateWrapper = new UpdateWrapper<>();
        int rows = flightDataMapper.updateById(flightData);
        return rows;
    }


    @Override
    public List<SelectDTO> getSelectDTO() {
        return List.of();
    }

    @Override
    public List<FlightData> getFlightDatasList(FlightDataQuery query) {

        MPJLambdaWrapper<FlightData> queryWrapper = new MPJLambdaWrapper<FlightData>()
                .selectAll(FlightData.class)
                .like( query.getFlightName()!=null, FlightData::getFlightName, query.getFlightName());

        List<FlightData> flightDataList = flightDataMapper.selectList(queryWrapper);
        return flightDataList;
    }

    @Override
    public String importFlightData(List<FlightData> list, boolean updateSupport, String operName) {
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        try {
            int successNum = 0;
            if (CollectionUtils.isNotEmpty(list)) {
                for (FlightData entity : list) {
                    successNum= flightDataMapper.insert(entity);
                    successNum++;
                }
            }
            successMsg.append("操作成功");
        }catch (Exception e){
            failureMsg.append("操作失败");
            throw new ServiceException(failureMsg.toString());
        }

        return successMsg.toString();
    }
}