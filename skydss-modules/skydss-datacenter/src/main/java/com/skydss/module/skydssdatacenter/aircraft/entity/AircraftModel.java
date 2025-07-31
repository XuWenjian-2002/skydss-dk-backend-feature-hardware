package com.skydss.module.skydssdatacenter.aircraft.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 航空器机型
 *
 * @author yjh 
 * @since 2024-08-12
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("aircraft_model")
public class AircraftModel extends BaseEntity implements Serializable {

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
	@Excel(name = "编号")
	private String code;

	/**
	* 机型名称
	*/
	@NotEmpty(message = "机型名称不能为空")
	@TableField("name")
	@Excel(name = "机型名称")
	private String name;

	/**
	* 生产厂家
	*/
	@NotEmpty(message = "厂商不能为空")
	@TableField("device_maker_id")
	@Excel(name = "生产厂家")
	private String deviceMakerId;




	@Excel(name = "设备制造商")
	@TableField(exist = false)
	private String deviceMakerName;

	/**
	* 设备类型 设备类型，多旋翼/固定翼/直升机/垂直起降固定翼/自转旋翼/飞艇/其它
	*/
	@NotEmpty(message = "设备类型不能为空")
	@TableField("type_code")
	@Excel(name = "设备类型")
	private String typeCode;

	/**
	 * 机翼类型
	 */
	@NotEmpty(message = "机翼类型不能为空")
	@TableField("wing_type_code")
	@Excel(name = "机翼类型")
	private String wingTypeCode;

	/**
	* 设备运行类型 设备运行类型，微型/轻型(I或 II)/小型(III)/中型(IV)/大型(X)
	*/
	@TableField("run_type_code")
	@Excel(name = "设备运行类型")
	private String runTypeCode;

	/**
	* 能源类型 能源类型，锂电池: ELC 油动发动机: PEF 燃料电池: FC 太阳能: SOL 固态氧化物燃料无人机: SOFC 混合动力无人机: HYB
	*/
	@TableField("energy_type_code")
	@Excel(name = "能源类型")
	private String energyTypeCode;

	/**
	* 起降方式 起降方式：垂直起降、跑道起降、短距起降、滑跑起降
	*/
	@NotEmpty(message = "起降方式不能为空")
	@TableField("takeoff_type_code")
	@Excel(name = "起降方式")
	private String takeoffTypeCode;

	/**
	* 控制链路方式 4G □ 5G □无线电公用波段 □卫星通信 □ 微波通信 □ 其他
	*/
	@TableField("control_link_type_code")
	@Excel(name = "控制链路方式")
	private String controlLinkTypeCode;

	/**
	* 飞控型号
	*/
	@TableField("flight_control_type_code")
	@Excel(name = "飞控型号")
	private String flightControlTypeCode;

	/**
	* 发动机型号
	*/
	@NotEmpty(message = "发动机型号不能为空")
	@TableField("engine_type_code")
	@Excel(name = "发动机型号")
	private String engineTypeCode;


	/**
	 * 发动机名称
	 */
	@NotEmpty(message = "发动机名称不能为空")
	@TableField("engine_name")
	@Excel(name = "发动机名称")
	private String engineName;

	/**
	* 卫星导航系统
	*/
	@TableField("satellite_navigation")
	@Excel(name = "卫星导航系统")
	private String satelliteNavigation;

	/**
	* 空机重量 单位：千克（kg）无人机机体、电池、燃料容器等固态装置重量总和，
	*/
	@NotNull(message = "空机重量不能为空")
	@TableField("empty_weight")
	@Excel(name = "空机重量")
	private BigDecimal emptyWeight;

	/**
	* 最大起飞重量 单位：千克（kg）
	*/
	@TableField("max_takeoff_weight")
	@Excel(name = "最大起飞重量")
	private BigDecimal maxTakeoffWeight;

	/**
	* 最大荷载 单位：千克（kg）
	*/
	@NotNull(message = "最大荷载不能为空")
	@TableField("payload")
	@Excel(name = "最大荷载")
	private BigDecimal payload;

	/**
	* 翼展 单位:毫米(mm)
	*/
	@TableField("wingspan")
	@Excel(name = "翼展")
	private Integer wingspan;

	/**
	* 最大外形尺寸长度 单位:毫米(mm)
	*/
	@TableField("max_length")
	@Excel(name = "最大外形尺寸长度")
	private Integer maxLength;

	/**
	* 最大外形尺寸宽度 单位:毫米(mm)
	*/
	@TableField("max_width")
	@Excel(name = "最大外形尺寸宽度")
	private Integer maxWidth;

	/**
	* 最大外形尺寸高度 单位:毫米(mm)
	*/
	@TableField("max_height")
	@Excel(name = "最大外形尺寸高度")
	private Integer maxHeight;

	/**
	* 最大飞行高度 单位:米(m)
	*/
	@TableField("max_flight_height")
	@Excel(name = "最大飞行高度")
	private BigDecimal maxFlightHeight;

	/**
	* 最大飞行海拔高度 单位:米(m)
	*/
	@TableField("max_flight_altitude")
	@Excel(name = "最大飞行海拔高度")
	private BigDecimal maxFlightAltitude;

	/**
	* 最大飞行半径 单位:米(m)
	*/
	@TableField("max_flight_radius")
	@Excel(name = "最大飞行半径")
	private Integer maxFlightRadius;

	/**
	* 最大续航里程 单位:千米(km)
	*/
	@NotNull(message = "最大航程不能为空")
	@TableField("max_range")
	@Excel(name = "最大续航里程")
	private BigDecimal maxRange;

	/**
	* 最大续航时间 单位:分(min)
	*/
	@TableField("max_endurance")
	@Excel(name = "最大续航时间")
	private Integer maxEndurance;

	/**
	* 最大悬停时间 单位:分(min)
	*/
	@TableField("max_hover_time")
	@Excel(name = "最大悬停时间")
	private Integer maxHoverTime;

	/**
	* 平均续航时间 单位:分(min)
	*/
	@TableField("avg_endurance")
	@Excel(name = "平均续航时间")
	private Integer avgEndurance;

	/**
	* 最大速度 单位:米每秒(m/s)
	*/
	@NotNull(message = "最大速度不能为空")
	@TableField("max_speed")
	@Excel(name = "最大速度")
	private Integer maxSpeed;

	/**
	* 最大上升速度 单位:米每秒(m/s)
	*/
	@TableField("max_rate0f_climb")
	@Excel(name = "最大上升速度")
	private Integer maxRate0fClimb;

	/**
	* 最大下降速率 单位:米每秒(m/s)
	*/
	@TableField("max_rate0f_decline")
	@Excel(name = "最大下降速率")
	private Integer maxRate0fDecline;

	/**
	* 典型爬升速度 单位:米每秒(m/s)
	*/
	@TableField("rate0f_climb")
	@Excel(name = "典型爬升速度")
	private Integer rate0fClimb;

	/**
	* 典型下降速率 单位:米每秒(m/s)
	*/
	@TableField("rate0f_decline")
	@Excel(name = "典型下降速率")
	private Integer rate0fDecline;

	/**
	* 最大可倾斜角度 单位：度
	*/
	@TableField("max_tilt_angle")
	@Excel(name = "最大可倾斜角度")
	private Integer maxTiltAngle;

	/**
	* 典型转弯率 选填项 单位：度每秒（°/s）
	*/
	@TableField("rate_of_turn")
	@Excel(name = "典型转弯率")
	private BigDecimal rateOfTurn;

	/**
	* 最大转弯率 选填项 单位：度每秒（°/s）
	*/
	@TableField("max_rate_of_turn")
	@Excel(name = "最大转弯率")
	private BigDecimal maxRateOfTurn;

	/**
	* 最低工作环境温度 单位：摄氏度
	*/
	@TableField("min_operate_temperature")
	@Excel(name = "最低工作环境温度")
	private Integer minOperateTemperature;

	/**
	* 最高工作环境温度 单位：摄氏度
	*/
	@TableField("max_operate_temperature")
	@Excel(name = "最高工作环境温度")
	private Integer maxOperateTemperature;

	/**
	* 最大抗风速度 单位: 米每秒(m/s)
	*/
	@NotNull(message = "最大抗风速度不能为空")
	@TableField("max_wind_resistance")
	@Excel(name = "最大抗风速度")
	private Integer maxWindResistance;

	/**
	* 悬停精度
	*/
	@TableField("hover_accuracy")
	@Excel(name = "悬停精度")
	private String hoverAccuracy;

	/**
	* 机载内存大小 单位：GB
	*/
	@TableField("onboard_memory")
	@Excel(name = "机载内存大小")
	private BigDecimal onboardMemory;

	/**
	* 影像传感器
	*/
	@TableField("image_sensor")
	@Excel(name = "影像传感器")
	private String imageSensor;

	/**
	* 镜头
	*/
	@TableField("lens")
	@Excel(name = "镜头")
	private String lens;

	/**
	* ISO范围
	*/
	@TableField("iso_range")
	@Excel(name = "ISO范围")
	private String isoRange;

	/**
	* 快门速度
	*/
	@TableField("shutter_speed")
	@Excel(name = "快门速度")
	private String shutterSpeed;

	/**
	* 最大照片尺寸
	*/
	@TableField("max_image_size")
	@Excel(name = "最大照片尺寸")
	private String maxImageSize;

	/**
	* 照片拍摄模式及参数
	*/
	@TableField("photo_modes")
	@Excel(name = "照片拍摄模式及参数")
	private String photoModes;

	/**
	* 图片格式
	*/
	@TableField("image_format")
	@Excel(name = "图片格式")
	private String imageFormat;

	/**
	* 录像分辨率
	*/
	@TableField("video_resolution")
	@Excel(name = "录像分辨率")
	private String videoResolution;

	/**
	* 视频格式
	*/
	@TableField("video_format")
	@Excel(name = "视频格式")
	private String videoFormat;

	/**
	* 视频最大码率
	*/
	@TableField("video_bitrate")
	@Excel(name = "视频最大码率")
	private String videoBitrate;

	/**
	* 支持文件系统
	*/
	@TableField("file_system")
	@Excel(name = "支持文件系统")
	private String fileSystem;

	/**
	* 色彩模式与采样方式
	*/
	@TableField("color_mode")
	@Excel(name = "色彩模式与采样方式")
	private String colorMode;

	/**
	* 数字变焦
	*/
	@TableField("digital_zoom")
	@Excel(name = "数字变焦")
	private String digitalZoom;

	/**
	* 最大轴距 单位:毫米(mm)
	*/
	@TableField("max_wheelbase")
	@Excel(name = "最大轴距")
	private Integer maxWheelbase;

	/**
	* 桨叶数量 单位;个
	*/
	@TableField("blade_number")
	@Excel(name = "桨叶数量")
	private Integer bladeNumber;

	/**
	* 电池型号
	*/
	@TableField("battery_model")
	@Excel(name = "电池型号")
	private String batteryModel;

	/**
	* 电池厂家
	*/
	@TableField("battery_manufacturer")
	@Excel(name = "电池厂家")
	private String batteryManufacturer;

	/**
	* 电池容量 单位: 毫安时
	*/
	@TableField("battery_capacity")
	@Excel(name = "电池容量")
	private Integer batteryCapacity;

	/**
	* 电池重量 单位：克
	*/
	@TableField("battery_weight")
	@Excel(name = "电池重量")
	private BigDecimal batteryWeight;

	/**
	* 电池标称电压 单位:V
	*/
	@TableField("battery_voltage")
	@Excel(name = "电池标称电压")
	private BigDecimal batteryVoltage;

	/**
	* 燃油容量 单位:升(L)
	*/
	@TableField("fuel_capacity")
	@Excel(name = "燃油容量")
	private Integer fuelCapacity;

	/**
	* 巡航速度 单位:米每秒(m/s)
	*/
	@NotNull(message = "巡航速度不能为空")
	@TableField("cruising_speed")
	@Excel(name = "巡航速度")
	private Integer cruisingSpeed;

	/**
	* 无线电台
	*/
	@TableField("radio_station")
	@Excel(name = "无线电台")
	private Integer radioStation;

	/**
	* 无线电台通信频率 选填项 单位：赫兹（GHz）
	*/
	@TableField("radio_frequency")
	@Excel(name = "无线电台通信频率")
	private BigDecimal radioFrequency;

	/**
	* 是否具备空域保持能力 无人机的空域保持能力指的是无人机在飞行过程中保持在指定空域内飞行的能力。这涉及到无人机的导航和控制系统，确保无人机能够在设定的飞行路径或区域内稳定飞行，而不偏离预定的空域。这种能力对于确保无人机安全飞行至关重要，特别是在繁忙的空域或者需要遵守严格飞行规则的区域，比如避开机场、军事设施或其他限制区域。
	*/
	@TableField("is_airspace_maintain")
	@Excel(name = "是否具备空域保持能力")
	private Integer isAirspaceMaintain;

	/**
	* 是否具备自动返航
	*/
	@TableField("is_automatic_return")
	@Excel(name = "是否具备自动返航")
	private Integer isAutomaticReturn;

	/**
	* 是否具备失控返航
	*/
	@TableField("is_out_of_control_return")
	@Excel(name = "是否具备失控返航")
	private Integer isOutOfControlReturn;

	/**
	* 是否具备低电量返航
	*/
	@TableField("is_low_battery_return")
	@Excel(name = "是否具备低电量返航")
	private Integer isLowBatteryReturn;

	/**
	* 是否具备避障功能
	*/
	@TableField("is_avoid_ability")
	@Excel(name = "是否具备避障功能")
	private Integer isAvoidAbility;

	/**
	* 是否具备降落保护功能
	*/
	@TableField("is_landing_protect")
	@Excel(name = "是否具备降落保护功能")
	private Integer isLandingProtect;

	/**
	* 是否具备电子围栏功能
	*/
	@TableField("is_electric_fence")
	@Excel(name = "是否具备电子围栏功能")
	private Integer isElectricFence;

	/**
	* 是否高原型
	*/
	@TableField("is_highland")
	@Excel(name = "是否高原型")
	private Integer isHighland;

	/**
	* 是否验证
	*/
	@TableField("is_validate")
	@Excel(name = "是否验证")
	private Integer isValidate;

	/**
	* 电子围栏证书编号
	*/
	@TableField("electric_fence_lce")
	@Excel(name = "电子围栏证书编号")
	private Integer electricFenceLce;

	/**
	* 指挥和控制频率
	*/
	@TableField("ctrrate")
	@Excel(name = "指挥和控制频率")
	private String ctrrate;

	/**
	* 导航方式
	*/
	@TableField("navmode")
	@Excel(name = "导航方式")
	private String navmode;

	/**
	* 自主能力
	*/
	@TableField("selfability")
	@Excel(name = "自主能力")
	private String selfability;

	/**
	* 无人驾驶航空器图片 存放路径
	*/
	@TableField("picture")
	private String picture;

	/**
	 * 三维模型文件 存放路径
	 */
	@TableField("three_d_model_file")
	private String  threeDModelFile;

	/**
	* 作业能力描述
	*/
	@TableField("operation_capacity")
	@Excel(name = "作业能力描述")
	private String operationCapacity;

	/**
	 * 使用次数
	 */
	@TableField("use_times")
	@Excel(name = "使用次数")
	private Integer useTimes;

	/**
	 * 跑道长度，单位：米
	 */
	@TableField("runway_length")
	@Excel(name = "跑道长度")
	private Integer runwayLength;

	/**
	 * 是否启用
	 */
	@TableField("is_enable")
	@Excel(name = "是否启用")
	private Integer isEnable;

//	@TableField(exist = false)
//	private DeviceMaker deviceMaker;

//	@TableField(exist = false)
//	private List<Aircraft> aircrafts;



}