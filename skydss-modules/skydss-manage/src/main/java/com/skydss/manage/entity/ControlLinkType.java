package com.skydss.manage.entity;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import com.skydss.manage.common.BaseEntity;
import lombok.EqualsAndHashCode;

/**
 * 控制链路方式 4G □ 5G □无线电公用波段 □卫星通信 □ 微波通信 □ 其他
 *
 * @author yjh 
 * @since 2024-08-26
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("control_link_type")
public class ControlLinkType extends BaseEntity implements Serializable {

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
	@NotEmpty(message = "名称不能为空")
	@TableField("name")
	private String name;

	/**
	* 编码
	*/
	@NotEmpty(message = "编码不能为空")
	@TableField("number")
	private String number;

	/**
	* 说明
	*/
	@TableField("description")
	private String description;

	/**
	* 频率
	*/
	@NotNull(message = "频率不能为空")
	@TableField("frequency")
	private Integer frequency;

}