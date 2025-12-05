package com.skydss.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.common.core.annotation.Excel;
import com.skydss.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 航空器
 *
 * @author ylp
 * @since 2024-08-12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("aircraft")
public class Aircraft extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@Excel(name = "主键")
	private String id;

	/**
	* 编号
	*/
	@TableField("code")
	@Excel(name = "编号" ,prompt = "唯一")
	private String code;

	/**
	* 名称
	*/
	@NotEmpty(message = "名称不能为空")
	@TableField("name")
	@Excel(name = "名称",prompt = "必填项")
	private String name;

	/**
	* 机型
	*/
//	@NotEmpty(message = "机型不能为空")
	@TableField("model_id")
	@Excel(name = "机型",prompt = "必填项")
	private String modelId;

	@TableField(exist = false)
	@Excel(name = "机型名称")
	private String modelName;

	/**
	* 机号
	*/
//	@NotEmpty(message = "机号不能为空")
	@TableField("number")
	@Excel(name = "机号")
	private String number;

	/**
	* 北斗号
	*/
//	@NotEmpty(message = "北斗号不能为空")
	@TableField("beidou")
	@Excel(name = "北斗号")
	private String beidou;

	/**
	* 地址码
	*/
//	@NotEmpty(message = "地址码不能为空")
	@TableField("address_code")
	@Excel(name = "地址码")
	private String addressCode;

	/**
	* 产品序列号(MSN) 由各无人机生产商自行定义无人机系统的出厂编号，由多位字符组成，产品序列号要求与实名认证系统注册的一致;
	*/
	@NotEmpty(message = "产品序列号(MSN)不能为空")
	@TableField("msn")
	@Excel(name = "产品序列号",prompt = "必填项")
	private String msn;

	/**
	 * 电池SN
	 */
	@NotEmpty(message = "电池SN不能为空")
	@TableField("battery_sn")
	@Excel(name = "电池SN",prompt = "必填项")
	private String batterySn;

	/**
	* 飞控系统序列号(FCSN) 由各生产商自行定义的飞控系统编号，由多个字符组成；
	*/
	@TableField("fcsn")
	@Excel(name = "飞控系统序列号")
	private String fcsn;

	/**
	* CPN 无人机云运营商(以下简称运营商)在云系统中为无人机生成的编号(CPN):由多个字符组成，仅对前六个字符有要求，这六个字符里的前三个字符为运营商编码，第四至第六字符代表无人机所属类别。第四字符代表无人机运行管理分类中的类别，即Ⅰ~Ⅶ，其对应关系见表 1:第五字符对应无人机所对应的类别，具体见表2，第六字符为保留位。
	*/
	@TableField("cpn")
	@Excel(name = "无人机云运营商")
	private String cpn;

	/**
	* 操控员
	*/
	@TableField("operator_id")
	@Excel(name = "操控员")
	private String operatorId;

	/**
	* 国际移动用户签约标识
	*/
	@TableField("imsi")
	@Excel(name = "国际移动用户签约标识")
	private String imsi;

	/**
	* 通信设备imei号
	*/
	@TableField("imei")
	@Excel(name = "通信设备imei号")
	private String imei;

	/**
	* 无人机生产备案身份标识信息
	*/
	@TableField("pvin")
	@Excel(name = "通信设备imei号")
	private String pvin;

	/**
	* 设备标志
	*/
	@TableField("vin")
	@Excel(name = "无人机生产备案身份标识信息")
	private String vin;

	/**
	* 运行场景分类 运行场景分类，代码见附录D
	*/
	@TableField("operation_type_code")
	@Excel(name = "运行场景分类")
	private String operationTypeCode;

	/**
	* 累计飞行距离 单位:千米(km)
	*/
	@TableField("total_flight_distance")
	@Excel(name = "累计飞行距离")
	private Integer totalFlightDistance;

	/**
	* 累计飞行时长 单位:分(min)
	*/
	@TableField("total_flight_duration")
	@Excel(name = "累计飞行时长")
	private Integer totalFlightDuration;

	/**
	* 累计飞行架次
	*/
	@TableField("total_flight_sorties")
	@Excel(name = "累计飞行架次")
	private Integer totalFlightSorties;

	/**
	* 发票日期 发票上标明的销售或交易发生的日期。
	*/
	@NotNull(message = "发票日期不能为空")
	@TableField("invoice_date")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
//	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "发票日期")
	private Date invoiceDate;

	/**
	* 最近保养日期 记录最近一次保养或检修的日期。
	*/
	@TableField("last_service_date")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
//	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "最近保养日期")
	private Date lastServiceDate;

	/**
	* 下次保养日期 预测下一次需要保养的日期
	*/
	@TableField("next_service_date")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
//	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "下次保养日期 ")
	private Date nextServiceDate;

	/**
	* 当前位置 无人机的当前位置，可能需要坐标或地址信息。
	*/
	@TableField("current_location")
	private String currentLocation;

	/**
	* 当前经度 使用WGS84坐标，单位：°，东经为正，西经为负，精确到小数点后7位
	*/
	@TableField("current_lng")
	private BigDecimal currentLng;

	/**
	* 当前纬度 使用WGS84坐标，单位：°，北纬为正，南纬为负，精确到小数点后7位
	*/
	@TableField("current_lat")
	private BigDecimal currentLat;

	/**
	* 状态 当前状态，如在役、退役、维修中等。
	*/
	@TableField("status")
	@Excel(name = "状态",prompt = "必填项")
	private String status;

//	@TableField(exist = false)
//	private AircraftModel aircraftModel;


	/**
	 * 实名登记标志
	 */
	@TableField("realname_registration_mark")
	@Excel(name = "实名登记标志")
	private String 	realnameRegistrationMark;

	/**
	 * 持有人
	 */
	@TableField("owner")
	@Excel(name = "持有人")
	private String owner;

	/**
	 * 是否启用
	 */
	@TableField("is_enable")
	private Integer isEnable;

	/**
	 * 持有人
	 */
	@TableField("source")
	private String source;



}