package com.skydss.hardware.domain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 无人机与其他设备绑定关系
 *
 * @author yjh
 * @since 2025-06-18
 */
@Data
@TableName("dss_binding_relation")
public class BindingRelationEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	* 绑定 ID
	*/
	@TableId(type = IdType.AUTO)
	private Integer id;

	/**
	* 无人机 ID
	*/
	@TableField("drone_id")
	private Integer droneId;

	/**
	* 被绑定设备的id
	*/
	@TableField("be_bound_device_id")
	private Integer beBoundDeviceId;

	/**
	* 设备类型
	*/
	@TableField("device_type")
	private String deviceType;

	/**
	* 状态（1正常 0停用）
	*/
	@TableField("status")
	private Object status;

	/**
	* 绑定时间
	*/
	@TableField("binding_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime bindingTime;

	/**
	* 创建者
	*/
	@TableField("create_by")
	private Long createBy;

	/**
	* 解绑时间
	*/
	@TableField("unbinding_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime unbindingTime;

	/**
	* 更新者
	*/
	@TableField("update_by")
	private Long updateBy;

}