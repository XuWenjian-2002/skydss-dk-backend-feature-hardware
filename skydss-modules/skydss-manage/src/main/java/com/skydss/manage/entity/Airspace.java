package com.skydss.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.manage.common.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 空域信息
 *
 * @author yjh 
 * @since 2024-09-18
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("airspace")
public class Airspace extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	private String id;

	/**
	* 名称
	*/
	@TableField("name")
	@NotEmpty(message = "空域名称不能为空")
	private String name;

	/**
	* 编号
	*/
	@TableField("code")
	private String code;

	/**
	* 高度限制 单位米
	*/
	@TableField("max_height")
	private BigDecimal maxHeight;

	/**
	* 空域类型
	*/
	@TableField("airspace_type_code")
	@NotEmpty(message = "空域类型不能为空")
	private String airspaceTypeCode;

	/**
	* 空域元数据
	*/
	@TableField("metadata")
	@NotEmpty(message = "空域元数据不能为空")
	private String metadata;

	/**
	 * 面积 单位
	 */
	@TableField("acreage")
	private String acreage;

	/**
	 * 周长 单位
	 */
	@TableField("perimeter")
	private String perimeter;

	/**
	* 是否启用 表示当前空域是否启用，0为否,1为是.
	*/
	@TableField("is_enable")
	private Integer isEnable;

	/**
	* 状态 启用、停用、禁用、管制、申请中
	*/
	@TableField("status")
	private String status;

//	@TableField("file_address")
//	private String fileAddress;
}