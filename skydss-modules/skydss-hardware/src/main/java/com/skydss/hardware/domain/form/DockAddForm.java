package com.skydss.hardware.domain.form;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;

import java.time.LocalDate;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
public class DockAddForm {

	@Schema(description = "品牌")
	@Length(min = 1, max = 10, message = "品牌长度是1到10字符之间")
	private String brand;

	@Schema(description = "型号")
	@Length(min = 1, max = 30, message = "型号长度是1到30字符之间")
	private String model;

	@Schema(description = "SN号")
	@Length(min = 1, max = 50, message = "SN号长度是1到50字符之间")
	@NotNull(message = "SN号不能为空")
	private String sn;

	@Schema(description = "名称")
	@Length(min = 1, max = 100, message = "名称长度是1到50字符之间")
	@NotNull(message = "名称不能为空")
	private String name;

	@Schema(description = "出厂日期")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Past(message = "出厂日期必须是过去的某一天")
	@NotNull(message = "出厂日期不能为空")
	private LocalDate dateManufacture;

	@Schema(description = "可收纳无人机数量")
	@Range(min = 1, max = 5, message = "可收纳无人机数量是1到5台之间")
	private Integer storage;

	@Schema(description = "最大运行海拔高度(米)")
	@Range(min = 1, max = 9000, message = "最大运行海拔高度(米)是1到9000米之间")
	private Integer maxAltitude;

	@Schema(description = "最大允许降落风速(米/秒)")
	@Range(min = 1, max = 50, message = "最大允许降落风速(米/秒)是1到50米/秒之间")
	private Integer maxWindSpeed;

	@Schema(description = "最高工作环境温度")
	@Range(min = 1, max = 60, message = "最高工作环境温度是1到60摄氏度之间")
	private Integer maxTemperature;

	@Schema(description = "最低工作环境温度")
	@Range(min = -60, max = 1, message = "最低工作环境温度是-60到1摄氏度之间")
	private Integer minTemperature;

	@Schema(description = "自定义字段(JSON字符串)")
	private JSONObject customize = new JSONObject();
}