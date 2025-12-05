package com.skydss.module.skydssactiviti.flightmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
//import com.skydss.common.datasource.annotation.Slave;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.flightmanage.entity.AircraftOperator;
import com.skydss.module.skydssactiviti.flightmanage.mapper.AircraftOperatorMapper;
import com.skydss.module.skydssactiviti.flightmanage.query.AircraftOperatorQuery;
import com.skydss.module.skydssactiviti.flightmanage.service.IAircraftOperatorService;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 无人机操控员登记信息
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-14
 */
@Service
//@Slave
public class AircraftOperatorServiceImpl extends ServiceImpl<AircraftOperatorMapper, AircraftOperator> implements IAircraftOperatorService {

    @Autowired
    private AircraftOperatorMapper aircraftOperatorMapper;

    @Override
    public IPage<AircraftOperator> getAircraftOperatorsPage(AircraftOperatorQuery query) {

        Page<AircraftOperator> page1 = new Page<>(query.getPage(), query.getSize());
        page1=aircraftOperatorMapper.getAircraftOperatorBySearchValue(page1,query.getSearchValue());
        return page1;
    }

    @Override
    public IPage<AircraftOperator> getAircraftOperatorsPageByAircraftOperatorQuery(AircraftOperatorQuery query) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        Page<AircraftOperator> page1 = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<AircraftOperator> mpjBaseJoin = new MPJLambdaWrapper<AircraftOperator>()
                .selectAll(AircraftOperator.class)
//                .eq(AircraftOperator::getCreateBy,sysUser.getUserId())
                .eq(StringUtils.isNotEmpty(query.getType()),AircraftOperator::getType,query.getType())
                .like(StringUtils.isNotEmpty(query.getLicenseNo()),AircraftOperator::getLicenseNo,query.getLicenseNo())
                .like(StringUtils.isNotEmpty(query.getLicenseTypeCode()),AircraftOperator::getLicenseTypeCode,query.getLicenseTypeCode());
        IPage<AircraftOperator> page = aircraftOperatorMapper.selectJoinPage(page1, AircraftOperator.class, mpjBaseJoin);
        return page;
    }

    @Override
    public AircraftOperator getInfoById(String id) {
        AircraftOperator aircraftOperator = aircraftOperatorMapper.selectById(id);
        return aircraftOperator;
    }

    @Override
    public int saveAircraftOperator(AircraftOperator aircraftOperator) {
        int rows = aircraftOperatorMapper.insert(aircraftOperator);
        return rows;
    }

    @Override
    public int updateAircraftOperator(AircraftOperator aircraftOperator) {
        UpdateWrapper<AircraftOperator> updateWrapper = new UpdateWrapper<>();
        int rows = aircraftOperatorMapper.updateById(aircraftOperator);
        return rows;
    }

}