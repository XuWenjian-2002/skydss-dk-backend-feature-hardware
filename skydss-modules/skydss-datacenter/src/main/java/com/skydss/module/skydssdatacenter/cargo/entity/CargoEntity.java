package com.skydss.module.skydssdatacenter.cargo.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 货物
 *
 * @author YLP
 * @since 1.0.0 2024-08-28
 */

@Data
@TableName("cargo")
public class CargoEntity extends BaseEntity implements Serializable {
	/**
	* 主键
	*/
	@TableId
	@Excel(name = "主键")
	private String id;

	/**
	* 货物名称
	*/
	@Excel(name = "货物名称")
	private String name;

	/**
	* 货物分类代码
	*/
	@Excel(name = "货物分类代码")
	private String categoryCode;

	/**
	* 重量
	*/
	@Excel(name = "重量")
	private Integer weight;

	/**
	* 体积
	*/
	@Excel(name = "体积")
	private Integer volume;

	/**
	* 数量
	*/
	@Excel(name = "数量")
	private Integer quantity;

	/**
	* 描述
	*/
	@Excel(name = "描述")
	private String description;

	/**
	* 价值
	*/
	@Excel(name = "价值")
	private Integer value;

	/**
	* 需求id
	*/
	@Excel(name = "需求id")
	private String demandId;



}