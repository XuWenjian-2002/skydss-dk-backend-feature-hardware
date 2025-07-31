package com.skydss.module.skydssdatacenter.aircraft.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.exception.ServiceException;
import com.skydss.common.core.utils.StringUtils;

import com.skydss.common.core.utils.bean.BeanUtils;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssdatacenter.aircraft.dto.AircraftDTO;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.entity.AircraftModel;
import com.skydss.module.skydssdatacenter.aircraft.mapper.AircraftMapper;
import com.skydss.module.skydssdatacenter.aircraft.mapper.AircraftModelMapper;
import com.skydss.module.skydssdatacenter.aircraft.query.AircraftQuery;
import com.skydss.module.skydssdatacenter.aircraft.service.IAircraftModelService;
import com.skydss.module.skydssdatacenter.aircraft.service.IAircraftService;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

    @Override
    @Transactional(readOnly = true)
    public IPage<Aircraft> getAircraftsPage(AircraftQuery query) {
        IPage<Aircraft> page = new Page<>(query.getPage(), query.getSize());

        MPJLambdaWrapper<Aircraft> mpjBaseJoin = new MPJLambdaWrapper<Aircraft>()
                .selectAll(Aircraft.class)
//                .selectAssociation(AircraftModel.class, Aircraft::getAircraftModel)
                .leftJoin(AircraftModel.class, AircraftModel::getId, Aircraft::getModelId)
                .selectAs(AircraftModel::getName, Aircraft::getModelName);

        if (StringUtils.isNotNull(query.getModelName())) {
            mpjBaseJoin.like(AircraftModel::getName, query.getModelName());
        }

        if (StringUtils.isNotNull(query.getCode())) {
            mpjBaseJoin.like(Aircraft::getCode,query.getCode());
        }

        if (StringUtils.isNotNull(query.getName())) {
            mpjBaseJoin.like(Aircraft::getName,query.getName());
        }

        if (StringUtils.isNotNull(query.getNumber())) {
            mpjBaseJoin.like(Aircraft::getNumber,query.getNumber());
        }

        if (StringUtils.isNotNull(query.getMsn())) {
            mpjBaseJoin.like(Aircraft::getMsn,query.getMsn());
        }

        if (StringUtils.isNotNull(query.getOperatorId())) {
            mpjBaseJoin.like(Aircraft::getOperatorId,query.getOperatorId());
        }

        if (StringUtils.isNotNull(query.getBeidou())) {
            mpjBaseJoin .like(Aircraft::getBeidou,query.getBeidou());
        }

        IPage<Aircraft> aircraftIPage = aircraftMapper.selectJoinPage(page, Aircraft.class, mpjBaseJoin);

        return aircraftIPage;
    }

    @Override
    public IPage<Aircraft> getAircraftsPageByNewQuery(AircraftQuery query) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        IPage<Aircraft> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<Aircraft> mpjBaseJoin = new MPJLambdaWrapper<Aircraft>()
                .selectAll(Aircraft.class)
                .selectAssociation(AircraftModel.class, Aircraft::getAircraftModel)
                .leftJoin(AircraftModel.class, AircraftModel::getId, Aircraft::getModelId)
                .selectAs(AircraftModel::getName, Aircraft::getModelName)
                .eq(Aircraft::getIsEnable,1)
                .eq(AircraftModel::getIsEnable,1);
//                .eq(Aircraft::getCreateBy,sysUser.getUserId())
                if(StringUtils.isNotEmpty(query.getMsn())){
                    mpjBaseJoin.like(Aircraft::getMsn,query.getMsn());
                }

                if (StringUtils.isNotEmpty(query.getRealnameRegistrationMark())){
                    mpjBaseJoin.like(Aircraft::getRealnameRegistrationMark,query.getRealnameRegistrationMark());
                }

        IPage<Aircraft> aircraftIPage = aircraftMapper.selectJoinPage(page, Aircraft.class, mpjBaseJoin);
        return aircraftIPage ;
    }

    @Override
    public List<Aircraft> getInfoByIdS(String[] id) {
        MPJLambdaWrapper<Aircraft> mpjBaseJoin = new MPJLambdaWrapper<Aircraft>()
                .selectAll(Aircraft.class)
                .selectAssociation(AircraftModel.class, Aircraft::getAircraftModel)
                .leftJoin(AircraftModel.class, AircraftModel::getId, Aircraft::getModelId)
                .selectAs(AircraftModel::getName, Aircraft::getModelName)
                .eq(Aircraft::getDeleted,0)
                .in(Aircraft::getId, Arrays.asList(id));
        List<Aircraft> aircrafts = aircraftMapper.selectJoinList(Aircraft.class,mpjBaseJoin);
        return aircrafts;
    }

    @Override
    public IPage<Aircraft> getInfoByIdSPage(String[] id, AircraftQuery query) {
        IPage<Aircraft> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<Aircraft> mpjBaseJoin = new MPJLambdaWrapper<Aircraft>()
                .selectAll(Aircraft.class)
                .selectAssociation(AircraftModel.class, Aircraft::getAircraftModel)
                .leftJoin(AircraftModel.class, AircraftModel::getId, Aircraft::getModelId)
                .selectAs(AircraftModel::getName, Aircraft::getModelName)
                .eq(Aircraft::getDeleted,0)
                .in(Aircraft::getId, Arrays.asList(id));
        IPage<Aircraft> aircraftIPage = aircraftMapper.selectJoinPage(page, Aircraft.class, mpjBaseJoin);
        return aircraftIPage;
    }

    @Override
    public List<Aircraft> getAircraftsList(AircraftQuery query) {
        MPJLambdaWrapper<Aircraft> mpjBaseJoin = new MPJLambdaWrapper<Aircraft>()
                .selectAll(Aircraft.class)
//                .selectAssociation(AircraftModel.class, Aircraft::getAircraftModel)
                .leftJoin(AircraftModel.class, AircraftModel::getId, Aircraft::getModelId)
                .selectAs(AircraftModel::getName, Aircraft::getModelName);

        if (StringUtils.isNotNull(query.getModelName())) {
            mpjBaseJoin.like(AircraftModel::getName, query.getModelName());
        }

        if (StringUtils.isNotNull(query.getCode())) {
            mpjBaseJoin.like(Aircraft::getCode,query.getCode());
        }

        if (StringUtils.isNotNull(query.getName())) {
            mpjBaseJoin.like(Aircraft::getName,query.getName());
        }

        if (StringUtils.isNotNull(query.getNumber())) {
            mpjBaseJoin.like(Aircraft::getNumber,query.getNumber());
        }

        if (StringUtils.isNotNull(query.getMsn())) {
            mpjBaseJoin.like(Aircraft::getMsn,query.getMsn());
        }

        if (StringUtils.isNotNull(query.getOperatorId())) {
            mpjBaseJoin.like(Aircraft::getOperatorId,query.getOperatorId());
        }

        if (StringUtils.isNotNull(query.getBeidou())) {
            mpjBaseJoin .like(Aircraft::getBeidou,query.getBeidou());
        }

        List<Aircraft> list = aircraftMapper.selectJoinList(Aircraft.class, mpjBaseJoin);

        return list;
    }

    @Override
    public Aircraft getInfoById(String id) {

        MPJLambdaWrapper<Aircraft> mpjBaseJoin = new MPJLambdaWrapper<Aircraft>()
                .selectAll(Aircraft.class)
//                .selectAssociation(AircraftModel.class, Aircraft::getAircraftModel)
                .leftJoin(AircraftModel.class, AircraftModel::getId, Aircraft::getModelId)
                .selectAs(AircraftModel::getName, Aircraft::getModelName)
                .eq(Aircraft::getId, id);

        Aircraft aircraft = aircraftMapper.selectJoinOne(Aircraft.class, mpjBaseJoin);
        return aircraft;
    }

    @Override
    public int saveAircraft(Aircraft aircraft) {

        int rows = aircraftMapper.insert(aircraft);
        return rows;
    }

    @Override
    public int updateAircraft(Aircraft aircraft) {
        UpdateWrapper<Aircraft> updateWrapper = new UpdateWrapper<>();
        int rows = aircraftMapper.updateById(aircraft);
        return rows;
    }

    @Override
    public String importAircraft(List<Aircraft> aircraftList, boolean updateSupport, String operName) {

        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        try {
            int successNum = 0;
            if (CollectionUtils.isNotEmpty(aircraftList)) {
                for (Aircraft aircraft : aircraftList) {
                    successNum= aircraftMapper.insert(aircraft);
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