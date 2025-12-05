package com.skydss.hardware.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.hardware.domain.entity.DroneEntity;
import com.skydss.hardware.domain.form.DroneAddForm;
import com.skydss.hardware.domain.form.DroneQueryForm;
import com.skydss.hardware.domain.form.DroneUpdateForm;
import com.skydss.hardware.domain.vo.BeBoundDeviceVo;
import com.skydss.hardware.domain.vo.DroneVO;
import com.skydss.hardware.domain.vo.DroneWithBindDeviceVo;
import com.skydss.hardware.mapper.BindingRelationMapper;
import com.skydss.hardware.mapper.DroneMapper;
import com.skydss.hardware.service.IDroneService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Service
public class DroneServiceImpl extends ServiceImpl<DroneMapper, DroneEntity> implements IDroneService {

    @Autowired
    private BindingRelationMapper bindingRelationMapper;

    @Override
    public IPage<DroneVO> list(DroneQueryForm droneForm) {
        // 分页数据
        IPage<DroneEntity> page = new Page<>(droneForm.getPage(), droneForm.getSize());
        // 查询条件
        LambdaQueryWrapper<DroneEntity> where = new LambdaQueryWrapper<>();
        where.eq(StringUtils.isNotEmpty(droneForm.getBrand()), DroneEntity::getBrand, droneForm.getBrand())
                .eq(StringUtils.isNotEmpty(droneForm.getModel()), DroneEntity::getModel, droneForm.getModel())
                .like(StringUtils.isNotEmpty(droneForm.getName()), DroneEntity::getName, droneForm.getName())
                .eq(Objects.nonNull(droneForm.getDateManufacture()), DroneEntity::getDateManufacture, droneForm.getDateManufacture())
                .le(Objects.nonNull(droneForm.getMaxCapacityLoad()), DroneEntity::getMaxCapacityLoad, droneForm.getMaxCapacityLoad())
                .le(Objects.nonNull(droneForm.getMaxWindSpeed()), DroneEntity::getMaxWindSpeed, droneForm.getMaxWindSpeed())
                .le(Objects.nonNull(droneForm.getMaxTemperature()), DroneEntity::getMaxTemperature, droneForm.getMaxTemperature())
                .ge(Objects.nonNull(droneForm.getMinTemperature()), DroneEntity::getMinTemperature, droneForm.getMinTemperature())
                .orderByDesc(DroneEntity::getStatus)
                .orderByDesc(DroneEntity::getUpdateTime)
                .orderByDesc(DroneEntity::getCreateTime)
                .orderByAsc(DroneEntity::getName);
        // 查询结果
        IPage<DroneEntity> list = this.page(page, where);
        List<DroneEntity> records = list.getRecords();
        List<Integer> ids = records.stream().map(DroneEntity::getId).collect(Collectors.toList());

        // 获取绑定设备信息并转换为Map便于查询
        List<DroneWithBindDeviceVo> droneWithBindDeviceVos = bindingRelationMapper.listDroneWithBindDevices(ids);
        Map<Integer, DroneWithBindDeviceVo> bindDeviceMap = droneWithBindDeviceVos.stream()
                .collect(Collectors.toMap(DroneWithBindDeviceVo::getDroneId, v -> v, (k1, k2) -> k1));

        // DroneEntity 转换为 DroneVO 并补充绑定设备信息
        List<DroneVO> collect = records.stream().map(droneEntity -> {
            DroneVO droneVO = new DroneVO(droneEntity);
            // 从Map中获取当前无人机的绑定设备信息
            DroneWithBindDeviceVo bindDeviceVo = bindDeviceMap.get(droneEntity.getId());
            if (Objects.nonNull(bindDeviceVo)) {
                List<BeBoundDeviceVo> beBoundDeviceList = new ArrayList();
                if (Objects.nonNull(bindDeviceVo.getBeBoundControlBox())) {
                    beBoundDeviceList.add(bindDeviceVo.getBeBoundControlBox());
                }
                if (Objects.nonNull(bindDeviceVo.getBeBoundDock())) {
                    beBoundDeviceList.add(bindDeviceVo.getBeBoundDock());
                }
                beBoundDeviceList.addAll(bindDeviceVo.getBeBoundPayloadList());
                droneVO.setBeBoundDeviceList(beBoundDeviceList);
            }
            return droneVO;
        }).collect(Collectors.toList());

        IPage<DroneVO> result = new Page<>(droneForm.getPage(), droneForm.getSize());
        BeanUtils.copyProperties(list, result);
        result.setRecords(collect);
        return result;
    }

    @Override
    public String add(DroneAddForm droneForm, Long userId) {
        if (!this.checkSn(droneForm.getSn())) {
            return "SN码已经存在";
        }
        if (!this.checkName(droneForm.getName())) {
            return "名称已经存在";
        }

        DroneEntity uav = new DroneEntity();
        BeanUtils.copyProperties(droneForm, uav);
        String customize = droneForm.getCustomize().isEmpty() ? null : JSONObject.toJSONString(droneForm.getCustomize());
        uav.setCustomize(customize);
        uav.setCreateBy(userId);
        uav.setCreateTime(LocalDateTime.now());
        uav.setUpdateTime(LocalDateTime.now());

        return this.save(uav) ? "" : "数据存储失败";
    }

    @Override
    public String update(DroneUpdateForm droneForm, Long userId) {
        DroneEntity uav = this.getOne(new LambdaQueryWrapper<DroneEntity>().eq(DroneEntity::getId, droneForm.getId()));
        if (Objects.isNull(uav)) {
            return "数据不存在";
        }

        if (!droneForm.getSn().equals(uav.getSn())) {
            return "SN码不能更新";
        }

        BeanUtils.copyProperties(droneForm, uav);
        String customize = droneForm.getCustomize().isEmpty() ? "" : JSONObject.toJSONString(droneForm.getCustomize());
        uav.setCustomize(customize);
        uav.setUpdateBy(userId);
        uav.setUpdateTime(LocalDateTime.now());

        return this.updateById(uav) ? "" : "数据更新失败";
    }

    @Override
    public String updateStatus(Integer id, Integer status, Long userId) {
        DroneEntity uav = this.getOne(new LambdaQueryWrapper<DroneEntity>().eq(DroneEntity::getId, id));
        if (Objects.isNull(uav)) {
            return "数据不存在";
        }

        if (uav.getStatus().equals(status)) {
            return "";
        }

        if (status != 1 && status != 0) {
            return "状态数据有误，仅支持启用与停用";
        }

        uav.setStatus(status);
        uav.setUpdateBy(userId);
        uav.setUpdateTime(LocalDateTime.now());

        return this.updateById(uav) ? "" : "状态数据更新失败";
    }

    @Override
    public Boolean checkSn(String sn) {
        LambdaQueryWrapper<DroneEntity> where = new LambdaQueryWrapper<>();
        where.eq(DroneEntity::getSn, sn);
        List<DroneEntity> list = this.list(where);
        return list.isEmpty();
    }

    /**
     * 获取所有无人机品牌（去重、非空）
     */
    @Override
    public List<String> getAllBrands() {
        LambdaQueryWrapper<DroneEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(DroneEntity::getBrand)
                .isNotNull(DroneEntity::getBrand)
                .ne(DroneEntity::getBrand, "")
                .groupBy(DroneEntity::getBrand)
                .orderByAsc(DroneEntity::getBrand);
        return listObjs(queryWrapper, o -> (String) o);
    }

    /**
     * 获取所有无人机型号（去重、非空）
     */
    @Override
    public List<String> getAllModels() {
        LambdaQueryWrapper<DroneEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(DroneEntity::getModel)
                .isNotNull(DroneEntity::getModel)
                .ne(DroneEntity::getModel, "")
                .groupBy(DroneEntity::getModel)
                .orderByAsc(DroneEntity::getModel);
        return listObjs(queryWrapper, o -> (String) o);
    }

    private Boolean checkName(String name) {
        LambdaQueryWrapper<DroneEntity> where = new LambdaQueryWrapper<>();
        where.eq(DroneEntity::getName, name);
        List<DroneEntity> list = this.list(where);
        return list.isEmpty();
    }
}