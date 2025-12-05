package com.skydss.hardware.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
@TableName("dss_type")
public class TypeEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	/**
	* ID	唯一标识
	*/
	@TableId(type = IdType.AUTO)
	private Integer id;

	/**
	* 父类型名称(仅有其它设备、挂载设备)
	*/
	private String parentTypeName;

	/**
	* 类型名称
	*/
	private String typeName;

	/**
	 * 状态（1正常 0停用）
	 */
	private Integer status;

	/**
	 * 创建者
	 */
	@TableField(value = "create_by", fill = FieldFill.INSERT)
	private Long createBy;

	/**
	 * 创建时间
	 */
	@TableField(value = "create_time", fill = FieldFill.INSERT)
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	/**
	 * 更新者
	 */
	@TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
	private Long updateBy;

	/**
	 * 更新时间
	 */
	@TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;
}