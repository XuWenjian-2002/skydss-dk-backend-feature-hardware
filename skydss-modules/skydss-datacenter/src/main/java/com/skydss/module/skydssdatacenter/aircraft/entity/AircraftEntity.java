package com.skydss.module.skydssdatacenter.aircraft.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

import lombok.Data;

/**
 * 航空器表
 * 
 * @author YLP
 * @email yanliping@skydss.com
 * @date 2024-07-22 10:12:01
 */
@Data
@TableName("aircraft")
public class AircraftEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId
	private String id;
	/**
	 * 编号
	 */
	private String code;
	/**
	 * 名称
	 */
	private String name;
	/**
	 * 机型
	 */
	private String modelId;
	/**
	 * 机号
	 */
	private String number;
	/**
	 * 北斗号
	 */
	private String beidou;
	/**
	 * 地址码
	 */
	private String addressCode;
	/**
	 * 产品序列号(MSN) 由各无人机生产商自行定义无人机系统的出厂编号，由多位字符组成，产品序列号要求与实名认证系统注册的一致;
	 */
	private String msn;
	/**
	 * 飞控系统序列号(FCSN) 由各生产商自行定义的飞控系统编号，由多个字符组成；
	 */
	private String fcsn;
	/**
	 * CPN 无人机云运营商(以下简称运营商)在云系统中为无人机生成的编号(CPN):由多个字符组成，仅对前六个字符有要求，这六个字符里的前三个字符为运营商编码，第四至第六字符代表无人机所属类别。第四字符代表无人机运行管理分类中的类别，即Ⅰ~Ⅶ，其对应关系见表 1:第五字符对应无人机所对应的类别，具体见表2，第六字符为保留位。
	 */
	private String cpn;
	/**
	 * 操控员
	 */
	private String operatorId;
	/**
	 * 国际移动用户签约标识
	 */
	private String imsi;
	/**
	 * 通信设备imei号
	 */
	private String imei;
	/**
	 * 无人机生产备案身份标识信息
	 */
	private String pvin;
	/**
	 * 设备标志
	 */
	private String vin;
	/**
	 * 最大续航时间 最大续航时间，单位：min
	 */
	private Integer maxFlyTime;
	/**
	 * 运行场景分类 运行场景分类，代码见附录D
	 */
	private String operationTypeCode;
	/**
	 * 累计飞行距离 单位:千米(km)
	 */
	private Integer totalFlightDistance;
	/**
	 * 累计飞行时长 单位:分(min)
	 */
	private Integer totalFlightDuration;
	/**
	 * 累计飞行架次
	 */
	private Integer totalFlightSorties;
	/**
	 * 购买日期 无人机的购买日期。
	 */
	private Date purchaseDate;
	/**
	 * 最近保养日期 记录最近一次保养或检修的日期。
	 */
	private Date lastServiceDate;
	/**
	 * 下次保养日期 预测下一次需要保养的日期
	 */
	private Date nextServiceDate;
	/**
	 * 位置 无人机的当前位置，可能需要坐标或地址信息。
	 */
	private String location;
	/**
	 * 状态 当前状态，如在役、退役、维修中等。
	 */
	private String status;
	/**
	 * 备注
	 */
	private String note;
	/**
	 * 创建时间
	 */
	private Date createTime;
	/**
	 * 修改时间
	 */
	private Date updateTime;

}
