package com.skydss.manage.entity;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.util.List;

import com.skydss.manage.common.BaseEntity;
import lombok.EqualsAndHashCode;

/**
 * 航空器机型
 *
 * @author yjh 
 * @since 2024-08-12
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("aircraft_model")
public class AircraftModel extends BaseEntity{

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
	* 机型名称
	*/
	@NotEmpty(message = "机型名称不能为空")
	@TableField("name")
	private String name;

	/**
	* 生产厂家
	*/
	@NotEmpty(message = "厂商不能为空")
	@TableField("device_maker_id")
	private String deviceMakerId;

	/**
	* 设备类型 设备类型，多旋翼/固定翼/直升机/垂直起降固定翼/自转旋翼/飞艇/其它
	*/
	@NotEmpty(message = "设备类型不能为空")
	@TableField("type_code")
	private String typeCode;

	/**
	 * 机翼类型
	 */
	@NotEmpty(message = "机翼类型不能为空")
	@TableField("wing_type_code")
	private String wingTypeCode;

	/**
	* 设备运行类型 设备运行类型，微型/轻型(I或 II)/小型(III)/中型(IV)/大型(X)
	*/
	@TableField("run_type_code")

	private String runTypeCode;

	/**
	* 能源类型 能源类型，锂电池: ELC 油动发动机: PEF 燃料电池: FC 太阳能: SOL 固态氧化物燃料无人机: SOFC 混合动力无人机: HYB
	*/
	@TableField("energy_type_code")
	private String energyTypeCode;

	/**
	* 起降方式 起降方式：垂直起降、跑道起降、短距起降、滑跑起降
	*/
	@NotEmpty(message = "起降方式不能为空")
	@TableField("takeoff_type_code")
	private String takeoffTypeCode;

	/**
	* 控制链路方式 4G □ 5G □无线电公用波段 □卫星通信 □ 微波通信 □ 其他
	*/
	@TableField("control_link_type_code")
	private String controlLinkTypeCode;

	/**
	* 飞控型号
	*/
	@TableField("flight_control_type_code")
	private String flightControlTypeCode;

	/**
	* 发动机型号
	*/
	@NotEmpty(message = "发动机型号不能为空")
	@TableField("engine_type_code")
	private String engineTypeCode;


	/**
	 * 发动机名称
	 */
	@NotEmpty(message = "发动机名称不能为空")
	@TableField("engine_name")
	private String engineName;

	/**
	* 卫星导航系统
	*/
	@TableField("satellite_navigation")
	private String satelliteNavigation;

	/**
	* 空机重量 单位：千克（kg）无人机机体、电池、燃料容器等固态装置重量总和，
	*/
	@NotNull(message = "空机重量不能为空")
	@TableField("empty_weight")
	private BigDecimal emptyWeight;

	/**
	* 最大起飞重量 单位：千克（kg）
	*/
	@TableField("max_takeoff_weight")
	private BigDecimal maxTakeoffWeight;

	/**
	* 最大荷载 单位：千克（kg）
	*/
//	@NotNull(message = "最大荷载不能为空")
	@TableField("payload")
	private BigDecimal payload;

	/**
	* 翼展 单位:毫米(mm)
	*/
	@TableField("wingspan")
	private Integer wingspan;

	/**
	* 最大外形尺寸长度 单位:毫米(mm)
	*/
	@TableField("max_length")
	private Integer maxLength;

	/**
	* 最大外形尺寸宽度 单位:毫米(mm)
	*/
	@TableField("max_width")
	private Integer maxWidth;

	/**
	* 最大外形尺寸高度 单位:毫米(mm)
	*/
	@TableField("max_height")
	private Integer maxHeight;

	/**
	* 最大飞行高度 单位:米(m)
	*/
	@TableField("max_flight_height")
	private BigDecimal maxFlightHeight;

	/**
	* 最大飞行海拔高度 单位:米(m)
	*/
	@TableField("max_flight_altitude")
	private BigDecimal maxFlightAltitude;

	/**
	* 最大飞行半径 单位:米(m)
	*/
	@TableField("max_flight_radius")
	private Integer maxFlightRadius;

	/**
	* 最大续航里程 单位:千米(km)
	*/
//	@NotNull(message = "最大航程不能为空")
	@DecimalMin(value = "0.01", inclusive = false, message = "最大航程不能小于0.01") // 最小值
	@DecimalMax(value = "1000000.00", inclusive = true, message = "最大航程不能超过1000000.00") // 最大值
	@TableField("max_range")
	private BigDecimal maxRange;

	/**
	* 最大续航时间 单位:分(min)
	*/
	@TableField("max_endurance")
	private Integer maxEndurance;

	/**
	* 最大悬停时间 单位:分(min)
	*/
	@TableField("max_hover_time")
	private Integer maxHoverTime;

	/**
	* 平均续航时间 单位:分(min)
	*/
	@TableField("avg_endurance")
	private Integer avgEndurance;

	/**
	* 最大速度 单位:米每秒(m/s)
	*/
//	@NotNull(message = "最大速度不能为空")
	@TableField("max_speed")
	private Integer maxSpeed;

	/**
	* 最大上升速度 单位:米每秒(m/s)
	*/
	@TableField("max_rate0f_climb")
	private Integer maxRate0fClimb;

	/**
	* 最大下降速率 单位:米每秒(m/s)
	*/
	@TableField("max_rate0f_decline")
	private Integer maxRate0fDecline;

	/**
	* 典型爬升速度 单位:米每秒(m/s)
	*/
	@TableField("rate0f_climb")
	private Integer rate0fClimb;

	/**
	* 典型下降速率 单位:米每秒(m/s)
	*/
	@TableField("rate0f_decline")
	private Integer rate0fDecline;

	/**
	* 最大可倾斜角度 单位：度
	*/
	@TableField("max_tilt_angle")
	private Integer maxTiltAngle;

	/**
	* 典型转弯率 选填项 单位：度每秒（°/s）
	*/
	@TableField("rate_of_turn")
	private BigDecimal rateOfTurn;

	/**
	* 最大转弯率 选填项 单位：度每秒（°/s）
	*/
	@TableField("max_rate_of_turn")
	private BigDecimal maxRateOfTurn;

	/**
	* 最低工作环境温度 单位：摄氏度
	*/
	@TableField("min_operate_temperature")
	private Integer minOperateTemperature;

	/**
	* 最高工作环境温度 单位：摄氏度
	*/
	@TableField("max_operate_temperature")
	private Integer maxOperateTemperature;

	/**
	* 最大抗风速度 单位: 米每秒(m/s)
	*/
	@NotNull(message = "最大抗风速度不能为空")
	@TableField("max_wind_resistance")
	private Integer maxWindResistance;

	/**
	* 悬停精度
	*/
	@TableField("hover_accuracy")
	private String hoverAccuracy;

	/**
	* 机载内存大小 单位：GB
	*/
	@TableField("onboard_memory")
	private BigDecimal onboardMemory;

	/**
	* 影像传感器
	*/
	@TableField("image_sensor")
	private String imageSensor;

	/**
	* 镜头
	*/
	@TableField("lens")
	private String lens;

	/**
	* ISO范围
	*/
	@TableField("iso_range")
	private String isoRange;

	/**
	* 快门速度
	*/
	@TableField("shutter_speed")
	private String shutterSpeed;

	/**
	* 最大照片尺寸
	*/
	@TableField("max_image_size")
	private String maxImageSize;

	/**
	* 照片拍摄模式及参数
	*/
	@TableField("photo_modes")
	private String photoModes;

	/**
	* 图片格式
	*/
	@TableField("image_format")
	private String imageFormat;

	/**
	* 录像分辨率
	*/
	@TableField("video_resolution")
	private String videoResolution;

	/**
	* 视频格式
	*/
	@TableField("video_format")
	private String videoFormat;

	/**
	* 视频最大码率
	*/
	@TableField("video_bitrate")
	private String videoBitrate;

	/**
	* 支持文件系统
	*/
	@TableField("file_system")
	private String fileSystem;

	/**
	* 色彩模式与采样方式
	*/
	@TableField("color_mode")
	private String colorMode;

	/**
	* 数字变焦
	*/
	@TableField("digital_zoom")
	private String digitalZoom;

	/**
	* 最大轴距 单位:毫米(mm)
	*/
	@TableField("max_wheelbase")
	private Integer maxWheelbase;

	/**
	* 桨叶数量 单位;个
	*/
	@TableField("blade_number")
	private Integer bladeNumber;

	/**
	* 电池型号
	*/
	@TableField("battery_model")
	private String batteryModel;

	/**
	* 电池厂家
	*/
	@TableField("battery_manufacturer")
	private String batteryManufacturer;

	/**
	* 电池容量 单位: 毫安时
	*/
	@TableField("battery_capacity")
	private Integer batteryCapacity;

	/**
	* 电池重量 单位：克
	*/
	@TableField("battery_weight")
	private BigDecimal batteryWeight;

	/**
	* 电池标称电压 单位:V
	*/
	@TableField("battery_voltage")
	private BigDecimal batteryVoltage;

	/**
	* 燃油容量 单位:升(L)
	*/
	@TableField("fuel_capacity")
	private Integer fuelCapacity;

	/**
	* 巡航速度 单位:米每秒(m/s)
	*/
	@NotNull(message = "巡航速度不能为空")
	@TableField("cruising_speed")
	private Integer cruisingSpeed;

	/**
	* 无线电台
	*/
	@TableField("radio_station")
	private Integer radioStation;

	/**
	* 无线电台通信频率 选填项 单位：赫兹（GHz）
	*/
	@TableField("radio_frequency")
	private BigDecimal radioFrequency;

	/**
	* 是否具备空域保持能力 无人机的空域保持能力指的是无人机在飞行过程中保持在指定空域内飞行的能力。这涉及到无人机的导航和控制系统，确保无人机能够在设定的飞行路径或区域内稳定飞行，而不偏离预定的空域。这种能力对于确保无人机安全飞行至关重要，特别是在繁忙的空域或者需要遵守严格飞行规则的区域，比如避开机场、军事设施或其他限制区域。
	*/
	@TableField("is_airspace_maintain")
	private Integer isAirspaceMaintain;

	/**
	* 是否具备自动返航
	*/
	@TableField("is_automatic_return")
	private Integer isAutomaticReturn;

	/**
	* 是否具备失控返航
	*/
	@TableField("is_out_of_control_return")
	private Integer isOutOfControlReturn;

	/**
	* 是否具备低电量返航
	*/
	@TableField("is_low_battery_return")
	private Integer isLowBatteryReturn;

	/**
	* 是否具备避障功能
	*/
	@TableField("is_avoid_ability")
	private Integer isAvoidAbility;

	/**
	* 是否具备降落保护功能
	*/
	@TableField("is_landing_protect")
	private Integer isLandingProtect;

	/**
	* 是否具备电子围栏功能
	*/
	@TableField("is_electric_fence")
	private Integer isElectricFence;

	/**
	* 是否高原型
	*/
	@TableField("is_highland")
	private Integer isHighland;

	/**
	* 是否验证
	*/
	@TableField("is_validate")
	private Integer isValidate;

	/**
	* 电子围栏证书编号
	*/
	@TableField("electric_fence_lce")
	private Integer electricFenceLce;

	/**
	* 指挥和控制频率
	*/
	@TableField("ctrrate")
	private String ctrrate;

	/**
	* 导航方式
	*/
	@TableField("navmode")
	private String navmode;

	/**
	* 自主能力
	*/
	@TableField("selfability")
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
	private String threeDModelFile;

	/**
	* 作业能力描述
	*/
	@TableField("device_model_key")
	private String deviceModelKey;

	/**
	 * 使用次数
	 */
	@TableField("use_times")
	private Integer useTimes;

	/**
	 * 跑道长度，单位：米
	 */
	@TableField("runway_length")
	private Integer runwayLength;

	/**
	 * 作业能力描述
	 */
	@TableField("operation_capacity")
	private String operationCapacity;

	/**
	 * 是否启用
	 */
	@TableField("is_enable")
	private Integer isEnable;

	@TableField(exist = false)
	private DeviceMaker deviceMaker;

	@TableField(exist = false)
	private List<Aircraft> aircrafts;

}