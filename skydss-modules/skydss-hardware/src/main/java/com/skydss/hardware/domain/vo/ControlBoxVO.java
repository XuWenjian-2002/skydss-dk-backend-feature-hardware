package com.skydss.hardware.domain.vo;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.hardware.domain.entity.ControlBoxEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
public class ControlBoxVO {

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

	@Schema(description = "连接网络的编号")
	private String internet;

	@Schema(description = "设备重量(克)")
	private Integer weight;

	@Schema(description = "最高工作环境温度")
	private Integer maxTemperature;

	@Schema(description = "最低工作环境温度")
	private Integer minTemperature;

	@Schema(description = "自定义字段(JSON)")
	private JSONObject customize;

	@Schema(description = "状态（1正常 0停用）")
	private Integer status;

	public ControlBoxVO(ControlBoxEntity controlBox) {
		BeanUtils.copyProperties(controlBox, this);
		this.customize = JSONObject.parseObject(controlBox.getCustomize());
	}
}