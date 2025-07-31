package com.skydss.manage.entity;

import com.skydss.manage.common.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;

/**
 * 货物
 *
 * @author yjh 
 * @since 2024-08-09
 */

@Data
@TableName("cargo")
public class Cargo extends BaseEntity {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	private String id;

	/**
	* 货物名称
	*/
	@TableField("name")
	@NotEmpty(message = "货物名称不能为空")
	private String name;

	/**
	* 货物分类代码
	*/
	@NotEmpty(message = "货物分类代码不能为空")
	@TableField("category_code")
	private String categoryCode;

	/**
	* 重量
	*/
	@NotNull(message = "重量不能为空")
	@TableField("weight")
	private BigDecimal weight;

	/**
	* 体积
	*/
	@NotNull(message = "体积不能为空")
	@TableField("volume")
	private BigDecimal volume;

	/**
	* 数量
	*/
	@NotNull(message = "数量不能为空")
	@TableField("quantity")
	private Integer quantity;

	/**
	* 描述
	*/
	@TableField("description")
	private String description;

	/**
	* 价值
	*/
	@TableField("value")
	private Integer value;

	/**
	* 需求id
	*/
	@TableField("demand_id")
	private String demandId;

	@TableLogic(value = "0",delval = "1")
	@TableField(value = "deleted", fill = FieldFill.INSERT)
	private Integer deleted;

	@TableField(exist = false)
	private CargoCategory cargoCategory;

}