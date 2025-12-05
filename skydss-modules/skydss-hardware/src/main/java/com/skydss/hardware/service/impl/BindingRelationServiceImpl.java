package com.skydss.hardware.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.hardware.domain.entity.*;
import com.skydss.hardware.domain.enums.DeviceTypeEnum;
import com.skydss.hardware.domain.form.BindDeviceForm;
import com.skydss.hardware.domain.form.UnbindDeviceForm;
import com.skydss.hardware.domain.vo.ControlBoxVO;
import com.skydss.hardware.domain.vo.DockVO;
import com.skydss.hardware.domain.vo.DroneWithBindDeviceVo;
import com.skydss.hardware.domain.vo.PayloadVO;
import com.skydss.hardware.mapper.BindingRelationMapper;
import com.skydss.hardware.service.IBindingRelationService;
import com.skydss.hardware.service.IDroneService;
import com.skydss.hardware.service.ITypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 无人机与其他设备绑定关系
 *
 * @author yjh
 * @since 2025-06-18
 */
@Service
public class BindingRelationServiceImpl extends ServiceImpl<BindingRelationMapper, BindingRelationEntity> implements IBindingRelationService {

    @Autowired
    private IDroneService droneService;

    @Autowired
    private ITypeService typeService;

    public static final String STATUS_ACTIVE = "1";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String bindDevices(BindDeviceForm bindDeviceForm, Long userid) {
        Integer droneId = bindDeviceForm.getDroneId();

        // 校验无人机是否存在
        String droneStatus = checkDroneStatus(droneId);
        if (droneStatus != null) return droneStatus;

        // 构建待绑定关系
        List<BindingRelationEntity> bindingList = bindDeviceForm.getBeBoundDeviceFormList().stream()
                .filter(beBoundDeviceForm -> beBoundDeviceForm.getBeBoundDeviceId() != null) // 过滤掉 deviceId 为 null 的数据
                .map(beBoundDeviceForm -> {
                    BindingRelationEntity binding = new BindingRelationEntity();
                    binding.setDroneId(droneId);
                    binding.setBeBoundDeviceId(beBoundDeviceForm.getBeBoundDeviceId());
                    binding.setDeviceType(beBoundDeviceForm.getDeviceType().getCode());
                    binding.setStatus(STATUS_ACTIVE);
                    binding.setBindingTime(LocalDateTime.now());
                    binding.setCreateBy(userid);
                    binding.setUpdateBy(userid);
                    return binding;
                })
                .collect(Collectors.toList());

        if (bindingList.isEmpty()) {
            return "";
        }

        // 检查当前要绑定的设备中是否包含多个“云盒”或“机场”类型设备
        String boxDockCount = checkBoxDockCount(bindingList);
        if (boxDockCount != null) return boxDockCount;

        // 移除已存在的设备
        removeExistingDevices(bindingList, droneId);

        // 查询数据库中是否已经存在“云盒”或“机场”类型的绑定
        String boxDockRepet = checkBoxDockRepet(droneId, bindingList);
        if (boxDockRepet != null) return boxDockRepet;

        // 保存绑定关系
        if (!bindingList.isEmpty()) {
            try {
                return this.saveBatch(bindingList) ? "" : "绑定失败";
            } catch (Exception e) {
                // 建议记录日志
                return "绑定过程中发生异常：" + e.getMessage();
            }
        }
        return "";
    }

    @Override
    public String unbindDevices(UnbindDeviceForm unbindDeviceForm, Long userid) {
        LambdaQueryWrapper<BindingRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BindingRelationEntity::getId, unbindDeviceForm.getBindingRelationIds());

        List<BindingRelationEntity> bindings = list(wrapper);
        if (bindings.isEmpty()) {
            return "";
        }

        // 更新解绑时间和状态
        bindings.forEach(b -> {
            b.setStatus("0");
            b.setUnbindingTime(LocalDateTime.now());
            b.setUpdateBy(userid);
        });
        return updateBatchById(bindings) ? "" : "解绑失败";
    }

    @Override
    public List<DroneWithBindDeviceVo> listDroneWithBindDevices(List<Integer> droneIds) {
        // 调用修改后的Mapper方法，传入集合参数
        return baseMapper.listDroneWithBindDevices(droneIds);
    }

    @Override
    public List<?> listUnboundDevices(DeviceTypeEnum deviceType) {
        switch (deviceType) {
            case DOCK:
                List<DockEntity> dockEntities = baseMapper.listUnboundDocks();
                List<DockVO> dockVos = new ArrayList<>(dockEntities.size());
                for (DockEntity entity : dockEntities) {
                    dockVos.add(new DockVO(entity));
                }
                return dockVos;
            case BOX:
                List<ControlBoxEntity> controlBoxEntities = baseMapper.listUnboundControlBoxes();
                List<ControlBoxVO> controlBoxVos = new ArrayList<>(controlBoxEntities.size());
                for (ControlBoxEntity entity : controlBoxEntities) {
                    controlBoxVos.add(new ControlBoxVO(entity));
                }
                return controlBoxVos;
            case PAYLOAD:
                List<PayloadEntity> payloadEntities = baseMapper.listUnboundPayloads();
                Map<Integer, String> typeNameMap = typeService.getTypeNameMap();

                List<PayloadVO> payloadVos = new ArrayList<>(payloadEntities.size());
                for (PayloadEntity entity : payloadEntities) {
                    Long typeKey = Optional.ofNullable(entity.getType())
                            .map(Number::longValue)
                            .orElse(-1L);
                    String payloadTypeName = typeNameMap.getOrDefault(typeKey, "");
                    payloadVos.add(new PayloadVO(entity, payloadTypeName));
                }
                return payloadVos;
            default:
                throw new IllegalArgumentException("不支持的设备类型: " + deviceType);
        }
    }

    private String checkDroneStatus(Integer droneId) {
        LambdaQueryWrapper<DroneEntity> droneWrapper = new LambdaQueryWrapper<>();
        droneWrapper.eq(DroneEntity::getId, droneId);
//                .eq(DroneEntity::getStatus, STATUS_ACTIVE);

        if (droneService.count(droneWrapper) == 0) {
            return "无人机不存在";
        }
        return null;
    }

    private static String checkBoxDockCount(List<BindingRelationEntity> bindingList) {
        long cloudBoxCount = bindingList.stream()
                .filter(b -> DeviceTypeEnum.BOX.name().equals(b.getDeviceType()))
                .count();

        if (cloudBoxCount > 1) {
            return "无法绑定：每个无人机最多只能绑定一个类型为“云盒”的设备";
        }

        long dockCount = bindingList.stream()
                .filter(b -> DeviceTypeEnum.DOCK.name().equals(b.getDeviceType()))
                .count();

        if (dockCount > 1) {
            return "无法绑定：每个无人机最多只能绑定一个类型为“机场”的设备";
        }
        return null;
    }

    private String checkBoxDockRepet(Integer droneId, List<BindingRelationEntity> bindingList) {
        LambdaQueryWrapper<BindingRelationEntity> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.eq(BindingRelationEntity::getDroneId, droneId)
                .in(BindingRelationEntity::getDeviceType, Arrays.asList(DeviceTypeEnum.BOX.name(), DeviceTypeEnum.DOCK.name()))
                .eq(BindingRelationEntity::getStatus, STATUS_ACTIVE);

        List<BindingRelationEntity> existingRecords = list(existingWrapper);

        boolean hasCloudBox = existingRecords.stream()
                .anyMatch(r -> DeviceTypeEnum.BOX.name().equals(r.getDeviceType()));
        if (hasCloudBox && bindingList.stream().anyMatch(r -> DeviceTypeEnum.BOX.name().equals(r.getDeviceType()))) {
            return "该无人机已绑定一个“云盒”设备，不能重复绑定";
        }

        boolean hasAirport = existingRecords.stream()
                .anyMatch(r -> DeviceTypeEnum.DOCK.name().equals(r.getDeviceType()));
        if (hasAirport && bindingList.stream().anyMatch(r -> DeviceTypeEnum.DOCK.name().equals(r.getDeviceType()))) {
            return "该无人机已绑定一个“机场”设备，不能重复绑定";
        }
        return null;
    }

    private void removeExistingDevices(List<BindingRelationEntity> bindingList, Integer droneId) {
        // 获取所有待绑定的设备ID用于查询
        List<Integer> beBoundIds = bindingList.stream()
                .map(BindingRelationEntity::getBeBoundDeviceId)
                .distinct()
                .collect(Collectors.toList());

        // 获取所有待绑定的类型列表用于查询
        List<String> typeNames = bindingList.stream()
                .map(BindingRelationEntity::getDeviceType)
                .distinct()
                .collect(Collectors.toList());

        // 构建查询条件：无人机ID、设备ID列表、状态、设备类型
        LambdaQueryWrapper<BindingRelationEntity> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(BindingRelationEntity::getDroneId, droneId)
                .eq(BindingRelationEntity::getStatus, STATUS_ACTIVE)
                .in(BindingRelationEntity::getBeBoundDeviceId, beBoundIds)
                .in(BindingRelationEntity::getDeviceType, typeNames);

        List<BindingRelationEntity> existingBindings = list(checkWrapper);

        // 构建 typeName -> 已绑定设备ID集合 的映射
        Map<String, Set<Integer>> existingTypeToDeviceMap = existingBindings.stream()
                .collect(Collectors.groupingBy(
                        BindingRelationEntity::getDeviceType,
                        Collectors.mapping(BindingRelationEntity::getBeBoundDeviceId, Collectors.toSet())
                ));

        // 移除已经绑定的 (typeName + deviceId)
        bindingList.removeIf(b -> {
            Set<Integer> existingDevices = existingTypeToDeviceMap.getOrDefault(b.getDeviceType(), Set.of());
            return existingDevices.contains(b.getBeBoundDeviceId());
        });
    }
}
