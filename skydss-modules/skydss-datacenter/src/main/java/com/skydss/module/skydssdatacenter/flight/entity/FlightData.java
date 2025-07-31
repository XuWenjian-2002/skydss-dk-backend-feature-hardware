package com.skydss.module.skydssdatacenter.flight.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.common.core.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 飞行数据表
 *
 * @author YLP
 * @since 2024-09-03
 */

@Data
@TableName("flight_data")
public class FlightData implements Serializable {

	private static final long serialVersionUID = 1L;
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	@Excel(name = "主键")
	private String id;

	@TableField("flight_name")
	@Excel(name = "航班名称")
	private String flightName;

	@TableField("lng")
	@Excel(name = "经度")
	private Object lng;

	@TableField("lat")
	@Excel(name = "纬度")
	private Object lat;

	@TableField("height")
	@Excel(name = "高度")
	private Object height;

	@TableField("create_time")
	@Excel(name = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;

}