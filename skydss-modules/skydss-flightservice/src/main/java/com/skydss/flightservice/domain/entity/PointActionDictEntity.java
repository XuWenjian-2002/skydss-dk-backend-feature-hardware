package com.skydss.flightservice.domain.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;

/**
 * 航点动作字典表，记录航点动作的编码及相关信息
 *
 * @author yjh 
 * @since 2025-07-04
 */

@Data
@TableName("dss_point_action_dict")
public class PointActionDictEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键，唯一标识
	*/
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

	/**
	* 动作编码
	*/
	@TableField("type_code")
	private Integer typeCode;

	/**
	* 动作名称
	*/
	@TableField("type_name")
	private String typeName;

	/**
	* 参数名称
	*/
	@TableField("param_name")
	private String paramName;

	/**
	* 参数描述
	*/
	@TableField("param_desc")
	private String paramDesc;

	/**
	* 最小值
	*/
	@TableField("min_value")
	private Double minValue;

	/**
	* 最大值
	*/
	@TableField("max_value")
	private Double maxValue;

}