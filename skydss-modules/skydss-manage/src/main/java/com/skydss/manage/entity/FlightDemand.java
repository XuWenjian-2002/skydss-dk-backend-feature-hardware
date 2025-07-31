package com.skydss.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.manage.entity.Cargo;
import com.skydss.manage.common.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 飞行需求
 * </p>
 *
 * @author yjh
 * @since 2024-08-07
 */
@Data
@TableName("flight_demand")
public class FlightDemand extends BaseEntity{

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 需求编号,需求唯一识别号
     */
    @TableField("demand_no")
    private String demandNo;

    /**
     * 需求名称
     */
    @NotEmpty(message = "需求名称不能为空")
    @TableField("name")
    private String name;

    /**
     * 需求组织
     */
    @TableField("organization_id")
    private String organizationId;


    /**
     * 需求组织名称
     */
    @TableField(exist = false)
    private String deptName;

    /**
     * 需求人员
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 需求类型编码
     */
    @NotEmpty(message = "需求类型编码不能为空")
    @TableField("type_code")
    private String typeCode;

    /**
     * 需求主题编码
     */
    @NotEmpty(message = "需求主题编码不能为空")
    @TableField("subject_code")
    private String subjectCode;

    /**
     * 描述
     */
    @TableField("description")
    private String description;

    /**
     * 发货地址
     */
    @TableField("shipping_address")
    private String shippingAddress;

    /**
     * 发货地址
     */
    @TableField("pictures")
    private String pictures;

    /**
     * 发货地址（经度） 使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位
     */
    @TableField("shipping_address_lng")
    private BigDecimal shippingAddressLng;

    /**
     * 发货地址（纬度） 使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位
     */
    @TableField("shipping_address_lat")
    private BigDecimal shippingAddressLat;

    /**
     * 收货地址
     */
    @TableField("receiving_address")
    private String receivingAddress;

    /**
     * 收货地址（经度） 使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位
     */
    @TableField("receiving_address_lng")
    private BigDecimal receivingAddressLng;

    /**
     * 收货地址（纬度） 使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位
     */
    @TableField("receiving_address_lat")
    private BigDecimal receivingAddressLat;

    /**
     * 收货时间
     */
    @TableField("receiving_time")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate receivingTime;

    /**
     * 需求状态 待处理、已分配、已完成、取消
     */
    @TableField("status")
    private String status;

    @TableField(exist = false)
    private List<Cargo> cargos = new ArrayList<>();

    @TableField(exist = false)
    private String flightMissionId;

    @TableField(exist = false)
    private String flightMissionName;
}
