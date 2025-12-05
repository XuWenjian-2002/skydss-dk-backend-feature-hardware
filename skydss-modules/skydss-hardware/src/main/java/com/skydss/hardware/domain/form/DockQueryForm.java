package com.skydss.hardware.domain.form;

import com.skydss.system.api.model.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
public class DockQueryForm extends BaseQuery {

	@Schema(description = "品牌")
	private String brand;

	@Schema(description = "型号")
	private String model;

	@Schema(description = "名称")
	private String name;

	@Schema(description = "出厂日期")
	private LocalDate dateManufacture;

	@Schema(description = "最大运行海拔高度(米)")
	private Integer maxAltitude;

	@Schema(description = "最大允许降落风速(米/秒)")
	private Integer maxWindSpeed;

	@Schema(description = "最高工作环境温度")
	private Integer maxTemperature;

	@Schema(description = "最低工作环境温度")
	private Integer minTemperature;

}