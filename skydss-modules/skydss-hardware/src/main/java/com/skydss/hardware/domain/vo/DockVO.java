package com.skydss.hardware.domain.vo;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.hardware.domain.entity.DockEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
public class DockVO {

	@Schema(description = "唯一标识")
	private Integer id;

	@Schema(description = "品牌")
	private String brand;

	@Schema(description = "型号")
	private String model;

	@Schema(description = "SN号")
	private String sn;

	@Schema(description = "名称")
	private String name;

	@Schema(description = "出厂日期")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate dateManufacture;

	@Schema(description = "可收纳无人机数量")
	private Integer storage;

	@Schema(description = "最大运行海拔高度(米)")
	private Integer maxAltitude;

	@Schema(description = "最大允许降落风速(米/秒)")
	private Integer maxWindSpeed;

	@Schema(description = "最高工作环境温度")
	private Integer maxTemperature;

	@Schema(description = "最低工作环境温度")
	private Integer minTemperature;

	@Schema(description = "自定义字段(JSON)")
	private JSONObject customize;

	@Schema(description = "状态（1正常 0停用）")
	private Integer status;

	public DockVO(DockEntity dock) {
		BeanUtils.copyProperties(dock, this);
		this.customize = JSONObject.parseObject(dock.getCustomize());
	}
}