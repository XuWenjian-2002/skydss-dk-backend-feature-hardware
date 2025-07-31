package com.skydss.module.skydssdatacenter.device.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 载具表
 *
 * @author YLP
 * @since 1.0.0 2024-08-29
 */

@Data
@TableName("carrier")
public class CarrierEntity extends BaseEntity implements Serializable {
	/**
	* 主键
	*/
	@TableId
	@Excel(name = "主键")
	private String id;

	/**
	* 编号
	*/
	@Excel(name = "编号")
	private String code;

	/**
	* 名称
	*/
	@Excel(name = "名称")
	private String name;

	/**
	* 体积 单位：立方米
	*/
	@Excel(name = "体积")
	private BigDecimal volume;

	/**
	* 容积 单位：立方米
	*/
	@Excel(name = "容积")
	private BigDecimal capacity;

	/**
	* 自重 单位：千克（kg）
	*/
	@Excel(name = "自重")
	private BigDecimal weight;

	/**
	* 载重 单位：千克（kg）
	*/
	@Excel(name = "载重")
	private BigDecimal loadCapacity;


	/**
	* 是否可用 表示载具当前是否可用，0为不可用或维护中,1为可用.
	*/
	@Excel(name = "是否可用")
	private Integer isEnable;



}