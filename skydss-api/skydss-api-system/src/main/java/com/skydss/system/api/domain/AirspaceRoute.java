package com.skydss.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

;

/**
 * 航道
 *
 * @author yjh 
 * @since 2024-11-26
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("airspace_route")
public class AirspaceRoute extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	private String id;

	/**
	* 航道名称
	*/
	@NotEmpty(message = "航道名称不能为空")
	@TableField("name")
	private String name;

	/**
	* 航道元数据
	*/
	@NotEmpty(message = "航道元数据不能为空")
	@TableField("metadata")
	private String metadata;

	/**
	* 高度类型 0为海拔高度，1为相对高度
	*/
	@NotEmpty(message = "高度类型不能为空")
	@TableField("height_type_code")
	private String heightTypeCode;

	/**
	* 高度 单位：m
	*/
	@NotNull(message = "高度不能为空")
	@TableField("height")
	private Integer height;

	/**
	* 航道宽度 单位米
	*/
	@TableField("width")
	@NotNull(message = "航道宽度不能为空")
	private Integer width;

	/**
	* 状态 草稿、待审批、已审批
	*/
	@TableField("status")
	private String status;

	/**
	* 是否锁定 表示当前航道是否锁定，0为否,1为是.
	*/
	@TableField("is_locked")
	private Integer isLocked;

}