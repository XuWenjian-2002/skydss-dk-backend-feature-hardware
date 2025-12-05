package com.skydss.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.manage.common.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 航空器
 *
 * @author yjh 
 * @since 2024-08-12
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("aircraft")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Aircraft extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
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
	* 机型
	*/
//	@NotEmpty(message = "机型不能为空")
	@TableField("model_id")
	private String modelId;

	/**
	* 机号
	*/
//	@NotEmpty(message = "机号不能为空")
	@TableField("number")
	private String number;

	/**
	* 北斗号
	*/
//	@NotEmpty(message = "北斗号不能为空")
	@TableField("beidou")
	private String beidou;

	/**
	* 地址码
	*/
//	@NotEmpty(message = "地址码不能为空")
	@TableField("address_code")
	private String addressCode;

	/**
	* 产品序列号(MSN) 由各无人机生产商自行定义无人机系统的出厂编号，由多位字符组成，产品序列号要求与实名认证系统注册的一致;
	*/
	@NotEmpty(message = "产品序列号(MSN)不能为空")
	@TableField("msn")
	private String msn;

	/**
	 * 电池SN
	 */
//	@NotEmpty(message = "电池SN不能为空")
	@TableField("battery_sn")
	private String batterySn;

	/**
	* 飞控系统序列号(FCSN) 由各生产商自行定义的飞控系统编号，由多个字符组成；
	*/
	@TableField("fcsn")
	private String fcsn;

	/**
	* CPN 无人机云运营商(以下简称运营商)在云系统中为无人机生成的编号(CPN):由多个字符组成，仅对前六个字符有要求，这六个字符里的前三个字符为运营商编码，第四至第六字符代表无人机所属类别。第四字符代表无人机运行管理分类中的类别，即Ⅰ~Ⅶ，其对应关系见表 1:第五字符对应无人机所对应的类别，具体见表2，第六字符为保留位。
	*/
	@TableField("cpn")
	private String cpn;

	/**
	* 操控员
	*/
	@TableField("operator_id")
	private String operatorId;

	/**
	* 国际移动用户签约标识
	*/
	@TableField("imsi")
	private String imsi;

	/**
	* 通信设备imei号
	*/
	@TableField("imei")
	private String imei;

	/**
	* 无人机生产备案身份标识信息
	*/
	@TableField("pvin")
	private String pvin;

	/**
	* 设备标志
	*/
	@TableField("vin")
	private String vin;

	/**
	* 运行场景分类 运行场景分类，代码见附录D
	*/
	@TableField("operation_type_code")
	private String operationTypeCode;

	/**
	* 累计飞行距离 单位:千米(km)
	*/
	@TableField("total_flight_distance")
	private Integer totalFlightDistance;

	/**
	* 累计飞行时长 单位:分(min)
	*/
	@TableField("total_flight_duration")
	private Integer totalFlightDuration;

	/**
	* 累计飞行架次
	*/
	@TableField("total_flight_sorties")
	private Integer totalFlightSorties;

	/**
	* 发票日期 发票上标明的销售或交易发生的日期。
	*/
//	@NotNull(message = "发票日期不能为空")
	@TableField("invoice_date")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate invoiceDate;

	/**
	* 最近保养日期 记录最近一次保养或检修的日期。
	*/
	@TableField("last_service_date")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date lastServiceDate;

	/**
	* 下次保养日期 预测下一次需要保养的日期
	*/
	@TableField("next_service_date")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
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
	private String status;

	/**
	 * 是否启用
	 */
	@TableField("is_enable")
	private Integer isEnable;

	/**
	 * 设备来源
	 */
	@TableField("source")
	private String source;

	@TableField(exist = false)
	private AircraftModel aircraftModel;


	@TableField(exist = false)
	private AircraftOperator aircraftOperator;

	@TableField(exist = false)
	private int isOnline;

}