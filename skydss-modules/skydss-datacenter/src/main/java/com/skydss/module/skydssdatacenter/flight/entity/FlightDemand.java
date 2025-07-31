package com.skydss.module.skydssdatacenter.flight.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 飞行需求表
 *
 * @author YLP
 * @since 2024-09-03
 */

@Data
@TableName("flight_demand")
public class FlightDemand extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	@Excel(name = "主键")
	private String id;

	/**
	* 需求编号,需求唯一识别号
	*/
	@TableField("demand_no")
	@Excel(name = "需求编号,需求唯一识别号")
	private String demandNo;

	/**
	* 需求名称
	*/
	@TableField("name")
	@Excel(name = "需求名称")
	private String name;

	/**
	* 需求组织
	*/
	@TableField("organization_id")
	@Excel(name = "需求组织")
	private Long organizationId;

	/**
	* 需求人员
	*/
	@TableField("user_id")
	@Excel(name = "需求人员")
	private Long userId;

	/**
	* 需求类型编码
	*/
	@TableField("type_code")
	@Excel(name = "需求类型编码")
	private String typeCode;

	/**
	* 需求主题编码
	*/
	@TableField("subject_code")
	@Excel(name = "需求主题编码")
	private String subjectCode;

	/**
	* 描述
	*/
	@TableField("description")
	@Excel(name = "描述")
	private String description;

	/**
	* 发货地址
	*/
	@TableField("shipping_address")
	@Excel(name = "发货地址")
	private String shippingAddress;

	/**
	* 发货地址（经度） 使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位
	*/
	@TableField("shipping_address_lng")
	@Excel(name = "发货地址（经度） 使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位")
	private BigDecimal shippingAddressLng;

	/**
	* 发货地址（纬度） 使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位
	*/
	@TableField("shipping_address_lat")
	@Excel(name = "收货地址（纬度） 使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位")
	private BigDecimal shippingAddressLat;

	/**
	* 收货地址
	*/
	@TableField("receiving_address")
	@Excel(name = "收货地址")
	private String receivingAddress;

	/**
	* 收货地址（经度） 使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位
	*/
	@TableField("receiving_address_lng")
	@Excel(name = "收货地址（经度） 使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位")
	private BigDecimal receivingAddressLng;

	/**
	* 收货地址（纬度） 使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位
	*/
	@TableField("receiving_address_lat")
	@Excel(name = "收货地址（纬度） 使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位")
	private BigDecimal receivingAddressLat;

	/**
	* 收货时间
	*/
	@TableField("receiving_time")
	@Excel(name = "收货时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date receivingTime;

	/**
	* 需求状态 待处理、已分配、已完成、取消
	*/
	@TableField("status")
	@Excel(name = "需求状态 待处理、已分配、已完成、取消")
	private String status;


	/**
	* 图片地址
	*/
	@TableField("pictures")
	@Excel(name = "图片地址")
	private String pictures;

}