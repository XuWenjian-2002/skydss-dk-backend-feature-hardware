package com.skydss.module.skydssactiviti.flightmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.module.skydssactiviti.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 飞行活动申请表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-14
 */

@Data
@TableName("flight_plan_apply")
public class FlightPlanApply extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	private String id;

	/**
	 * 任务名称
	 */
	@TableField("name")
	private String name;

	/**
	* 飞行计划申请编号
	*/
	@TableField("plan_req_no")
	private String planReqNo;



	/**
	* 申请状态;0 代表拒绝
，1 代表通过，
 2 代表待审核
	*/
	@TableField("state")
	private String state;

	/**
	* 起飞确认
	*/
	@TableField("takeoff_confirmation")
	private String takeoffConfirmation;

	/**
	* 降落报告
	*/
	@TableField("landing_report")
	private String landingReport;

	/**
	* 任务性质;
	*/
	@TableField("mission_type_code")
	private String missionTypeCode;

	/**
	* 操控模式
	*/
	@TableField("control_mode")
	private String controlMode;

	/**
	* 飞行模式
	*/
	@TableField("flight_mode")
	private String flightMode;

	/**
	* 预计开始时间/预计飞行时间;飞行任务预计开始时间
	*/
	@TableField("start_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;

	/**
	* 预计结束时间;飞行任务预计结束时间
	*/
	@TableField("end_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;

	/**
	* 最大飞行高度（米）
	*/
	@TableField("maximum_flight_altitude")
	private String maximumFlightAltitude;

	/**
	* 应急处置程序
	*/
	@TableField("emergency_procedure")
	private String emergencyProcedure;

	/**
	* 特殊飞行保障需求
	*/
	@TableField("special_flight_support_requirements")
	private String specialFlightSupportRequirements;

	/**
	* 起降备降场地
	*/
	@TableField("takeoff_and_landing_alternate_site")
	private String takeoffAndLandingAlternateSite;

	/**
	* 通信、导航和被监视能力
	*/
	@TableField("communication_navigation_surveillance_capabilities")
	private String communicationNavigationSurveillanceCapabilities;

	/**
	* 飞行速度和进出空域方法
	*/
	@TableField("flight_speed_methods_for_entering_exiting_airspace")
	private String flightSpeedMethodsForEnteringExitingAirspace;

	/**
	* 指挥控制链路无线电频率以及占用带宽
	*/
	@TableField("radio_frequency_occupied_control_link_bandwidth")
	private String radioFrequencyOccupiedControlLinkBandwidth;

	/**
	* 二次雷达应答机或有关自动监视设备代码
	*/
	@TableField("secondary_radar_transponder_surveillance_equipment")
	private String secondaryRadarTransponderSurveillanceEquipment;

	/**
	* 备注/其他必要信息
	*/
	@TableField("remark")
	private String remark;

	/**
	* 是否涉及以下活动
	*/
	@TableField("involve_the_following_activities")
	private String involveTheFollowingActivities;

	@TableField(exist = false)
	private String[] involveActivities;

	/**
	* 申请流水号
	*/
	@TableField("req_serial_no")
	private String reqSerialNo;

	/**
	* 系统流水号;民用无人驾驶航空器空中交通管理信息服务系统为本次空域申请生成的系统流水号
	*/
	@TableField("utm_no")
	private String utmNo;

	/**
	* 申请者类型;代码，1->组织机构；2->个人
	*/
	@TableField("applicant_type_code")
	private String applicantTypeCode;

	/**
	* 申请用户;申请航空飞行计划的单位或个人。
	*/
	@TableField("applicant")
	private String applicant;

	/**
	* 航空器
	*/
	@TableField("aircraft_id")
	private String aircraftId;

	/**
	* 民航局无人机实名登记编号
	*/
	@TableField("regno")
	private String regno;

	/**
	* 操控员ID;执行本次飞行的操控员ID。
	*/
	@TableField("operator_id")
	private String operatorId;

	/**
	* 申请空域;空域元数据[空域/airspace]的数据，一个或多个空域。对隔离空域申请，空域类型缺省填写3:；对于空域申请，空域类型缺省填写
	*/
	@TableField("airspaces")
	private String airspaces;

	/**
	* 起飞起降场
	*/
	@TableField("take_off_airport_id")
	private String takeOffAirportId;

	/**
	* 降落起降场
	*/
	@TableField("land_airport_id")
	private String landAirportId;

	/**
	* 备降起降场
	*/
	@TableField("alternate_airport_id")
	private String alternateAirportId;

	/**
	* 文件资料;存放地址
	*/
	@TableField("files")
	private String files;

	/**
	* 飞行活动类型：是否紧急任务;代码，0->普通计划；1->紧急任务；2->非常紧急任务；
	*/
	@TableField("is_emergency")
	private String isEmergency;

	/**
	* 是否超视距飞行
	*/
	@TableField("is_beyond_visual_range")
	private String isBeyondVisualRange;

	/**
	* 飞行规则;航空器的飞行规则。 示例：仪表飞行/目视飞行/仪表+目视飞行。
	*/
	@TableField("fly_rule")
	private String flyRule;

	/**
	* 运行场景分类
	*/
	@TableField("operation_type_code")
	private String operationTypeCode;

	/**
	* 联系人姓名;申请联系人。
	*/
	@TableField("contact_name")
	private String contactName;

	/**
	* 联系人手机号;申请联系人的手机号码。
	*/
	@TableField("contact_phone")
	private String contactPhone;

	/**
	* 空域申请编号
	*/
	@TableField("airspace_no")
	private String airspaceNo;

	/**
	* 申请理由;申请的具体理由或备注
	*/
	@TableField("reason")
	private String reason;

	/**
	* 民航管理单位回执时间;当airForceStatus==0或1时，填入收到审批结果的时间
	*/
	@TableField("act_resp_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date actRespTime;

	/**
	* 民航管理单位批复说明;当airForceStatus==0或1时，填入收到的批复说明
	*/
	@TableField("act_msg")
	private String actMsg;

	/**
	* 计划申请回执文件地址;infoType==1时，填入飞行计划申请批复文件地址
	*/
	@TableField("plan_receipt_file_url")
	private String planReceiptFileUrl;


//	/**
//	 * 短信验证码
//	 */
//    private String  verificationCode;




	/**
	 * 起飞准备情况
	 */
	@TableField("takeoff_prepare_condition")
	private String takeoffPrepareCondition;

	/**
	 * 任务批准文件上传地址
	 */
	@TableField("url")
	private String url;

	@TableField(exist = false)
	private String[] aircraftIds;



	@TableField(exist = false)
	private String[] operatorIds;



	@TableField(exist = false)
	private String[] airspaceIds;

	@TableField(exist = false)
	private String applicantName;

	/**
	 * 业务模块
	 */
	@TableField("approval_name")
	private String approvalName;

//	/**
//	 * 审批意见
//	 */
//	@TableField("approval_opinion")
//	private String approvalOpinion;

}