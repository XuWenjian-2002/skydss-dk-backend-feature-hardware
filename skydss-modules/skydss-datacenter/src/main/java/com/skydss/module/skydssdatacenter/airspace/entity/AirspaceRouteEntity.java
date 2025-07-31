package com.skydss.module.skydssdatacenter.airspace.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 空域信息_航线
 *
 * @author YLP yanliping@skydsss.com
 * @since 1.0.0 2024-08-30
 */

@Data
@TableName("airspace_route")
public class AirspaceRouteEntity extends BaseEntity implements Serializable {
	/**
	* 主键
	*/
	@TableId
	@Excel(name = "主键")
	private String id;

	/**
	* 空域点信息,按顺序表示航线点
	*/
	@Excel(name = "空域点信息")
	private String pointList;

	/**
	* 航点个数
	*/
	@Excel(name = "航点个数")
	private Integer pointNumber;

	/**
	* 起飞点
	*/
	@Excel(name = "起飞点")
	private String startAirport;

	/**
	* 降落点
	*/
	@Excel(name = "降落点")
	private String endAirport;

	/**
	* 航路宽度 单位千米
	*/
	@Excel(name = "航路宽度")
	private BigDecimal width;

	/**
	* 航向
	*/
	@Excel(name = "航向")
	private String direction;

	/**
	* 性质 物流航路、旅客航路、应急航路、伴随航路
	*/
	@Excel(name = "性质")
	private String type;



}