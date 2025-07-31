package com.skydss.manage.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import com.skydss.manage.common.BaseEntity;
import lombok.EqualsAndHashCode;

/**
 * 载具表
 *
 * @author yjh 
 * @since 2024-08-26
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("carrier")
public class Carrier extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	private String id;

	/**
	* 编号
	*/
	@TableField("code")
	private String code;

	/**
	* 名称
	*/
	@TableField("name")
	private String name;

	/**
	* 体积 单位：立方米
	*/
	@TableField("volume")
	private BigDecimal volume;

	/**
	* 容积 单位：立方米
	*/
	@TableField("capacity")
	private BigDecimal capacity;

	/**
	* 自重 单位：千克（kg）
	*/
	@TableField("weight")
	private BigDecimal weight;

	/**
	* 载重 单位：千克（kg）
	*/
	@TableField("load_capacity")
	private BigDecimal loadCapacity;

	/**
	* 是否可用 表示载具当前是否可用，0为不可用或维护中,1为可用.
	*/
	@TableField("is_enable")
	private Object isEnable;

}