package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.manage.entity.Cargo;
import com.skydss.manage.mapper.CargoMapper;
import com.skydss.manage.common.CodeGeneratorService;
import com.skydss.manage.entity.FlightDemand;
import com.skydss.manage.entity.FlightMission;
import com.skydss.manage.mapper.FlightDemandMapper;
import com.skydss.manage.query.FlightDemandQuery;
import com.skydss.manage.service.IFlightDemandService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.system.api.domain.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 飞行需求 服务实现类
 * </p>
 *
 * @author yjh
 * @since 2024-08-07
 */
@Service
public class FlightDemandServiceImpl extends ServiceImpl<FlightDemandMapper, FlightDemand> implements IFlightDemandService {

    @Autowired
    private FlightDemandMapper flightDemandMapper;

    @Autowired
    private CargoMapper cargoMapper;

    @Autowired
    private CodeGeneratorService codeGeneratorService;

    @Override
    public IPage<FlightDemand> getFlightDemandsPage(FlightDemandQuery query) {

        IPage<FlightDemand> page = new Page<>(query.getPage(), query.getSize());

        MPJLambdaWrapper<FlightDemand> mpjlambdaWrapper = new MPJLambdaWrapper<FlightDemand>()
                .select(FlightDemand::getId)
                .leftJoin(FlightMission.class, FlightMission::getFlightDemandId, FlightDemand::getId);

        if (StringUtils.isNotBlank(query.getName())) {
            mpjlambdaWrapper.like(FlightDemand::getName, query.getName());
        }
        Integer isAssociatedMission = query.getIsAssociatedMission();
        if (isAssociatedMission != null && isAssociatedMission == 0) {
            mpjlambdaWrapper.isNull(FlightMission::getId);
        }
        IPage<FlightDemand> flightDemandIPage = flightDemandMapper.selectJoinPage(page, FlightDemand.class, mpjlambdaWrapper);

        List<FlightDemand> records = flightDemandIPage.getRecords();
        List<String> ids = records.stream().map(FlightDemand::getId).collect(Collectors.toList());

        MPJLambdaWrapper<FlightDemand> mpjlambdaWrapperJoin = new MPJLambdaWrapper<FlightDemand>()
                .selectAll(FlightDemand.class)
                .selectCollection(Cargo.class, FlightDemand::getCargos)
                .selectAs(FlightMission::getId, FlightDemand::getFlightMissionId)
                .selectAs(FlightMission::getName, FlightDemand::getFlightMissionName)
                .leftJoin(Cargo.class, Cargo::getDemandId, FlightDemand::getId)
                .leftJoin(FlightMission.class, FlightMission::getFlightDemandId, FlightDemand::getId);
        if (!ids.isEmpty()) {
            mpjlambdaWrapperJoin.in(FlightDemand::getId, ids);
            records = flightDemandMapper.selectJoinList(FlightDemand.class, mpjlambdaWrapperJoin);
        }
        flightDemandIPage.setRecords(records);
        return flightDemandIPage;

    }

    @Override
    public FlightDemand getInfoById(String id) {

        MPJLambdaWrapper<FlightDemand> mpjBaseJoin = new MPJLambdaWrapper<FlightDemand>()
                .selectAll(FlightDemand.class)
                .selectCollection(Cargo.class, FlightDemand::getCargos)
                .leftJoin(Cargo.class, Cargo::getDemandId, FlightDemand::getId)
                .eq(FlightDemand::getId, id);

        FlightDemand flightDemand = flightDemandMapper.selectJoinOne(FlightDemand.class, mpjBaseJoin);
        return flightDemand;
    }

    @Override
    public int saveFlightDemand(FlightDemand flightDemand) {

        SysUser sysUser = SecurityUtils.getLoginUser().getSysUser();
        flightDemand.setUserId(sysUser.getUserId());
        flightDemand.setOrganizationId(String.valueOf(sysUser.getDeptId()));
        flightDemand.setDemandNo(codeGeneratorService.generateDemandNo());

        int rows = flightDemandMapper.insert(flightDemand);
        relateCargoToFlightDemand(flightDemand);
        return rows;
    }

    @Override
    public int updateFlightDemand(FlightDemand flightDemand) {

        UpdateWrapper<Cargo> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("demand_id", flightDemand.getId())
                .set("demand_id", null);
        // 执行更新操作
        int update = cargoMapper.update(updateWrapper);
        int i = flightDemandMapper.updateById(flightDemand);
        relateCargoToFlightDemand(flightDemand);

        return i;
    }

    private void relateCargoToFlightDemand(FlightDemand flightDemand) {
        List<Cargo> cargos = flightDemand.getCargos();

        if (cargos != null && !cargos.isEmpty()) {
            for (Cargo cargo : cargos) {
                cargo.setDemandId(flightDemand.getId());
                cargoMapper.updateById(cargo);
            }
        }
    }

}
