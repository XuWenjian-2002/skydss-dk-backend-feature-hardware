package com.skydss.module.skydssdatacenter.cargo.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 货物分类
 *
 * @author YLP
 * @since 1.0.0 2024-08-28
 */

@Data
@TableName("cargo_category")
public class CargoCategoryEntity extends BaseEntity implements Serializable {
	/**
	* 主键
	*/
	@TableId
	@Excel(name = "主键")
	private String id;

	/**
	* 代码
	*/
	@Excel(name = "代码")
	private String code;

	/**
	* 层级
	*/
	@Excel(name = "层级")
	private Integer grade;

	/**
	* 货类名称
	*/
	@Excel(name = "货类名称")
	private String name;

	/**
	* 货类英文名称
	*/
	@Excel(name = "货类英文名称")
	private String engName;

	/**
	* 上级分类
	*/
	@Excel(name = "上级分类")
	private String parentCode;



}