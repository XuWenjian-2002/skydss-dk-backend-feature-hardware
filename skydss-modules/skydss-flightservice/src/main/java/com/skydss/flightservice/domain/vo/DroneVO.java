package com.skydss.flightservice.domain.vo;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.flightservice.domain.entity.DroneEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
@Schema(description = "无人机VO")
@NoArgsConstructor
@AllArgsConstructor
public class DroneVO {

	@Schema(description = "唯一标识")
	private Long id;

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

	@Schema(description = "最大载重(斤)")
	private Integer maxCapacityLoad;

	@Schema(description = "最大抗风速(米/秒)")
	private Integer maxWindSpeed;

	@Schema(description = "最高工作环境温度")
	private Integer maxTemperature;

	@Schema(description = "最低工作环境温度")
	private Integer minTemperature;

	@Schema(description = "自定义字段(JSON)")
	private JSONObject customize;

	@Schema(description = "状态（1正常 0停用）")
	private Integer status;

	public DroneVO(DroneEntity uav) {
		BeanUtils.copyProperties(uav, this);
		this.customize = JSONObject.parseObject(uav.getCustomize());
	}
}