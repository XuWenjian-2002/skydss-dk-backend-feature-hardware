package com.skydss.manage.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import com.skydss.manage.common.BaseEntity;
import lombok.EqualsAndHashCode;

/**
 * 货物分类
 *
 * @author yjh 
 * @since 2024-08-09
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("cargo_category")
public class CargoCategory extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	private String id;

	/**
	* 代码
	*/
	@TableField("code")
	private String code;

	/**
	* 层级
	*/
	@TableField("grade")
	private Integer grade;

	/**
	* 货类名称
	*/
	@TableField("name")
	private String name;

	/**
	* 货类英文名称
	*/
	@TableField("eng_name")
	private String engName;

	/**
	* 上级分类
	*/
	@TableField("parent_code")
	private String parentCode;

}