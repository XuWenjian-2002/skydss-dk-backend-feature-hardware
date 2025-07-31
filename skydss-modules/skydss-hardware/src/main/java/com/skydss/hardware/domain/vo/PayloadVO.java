package com.skydss.hardware.domain.vo;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.hardware.domain.entity.PayloadEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@Data
public class PayloadVO {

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

	@Schema(description = "挂载设备类型(摄像头、喊话器等)")
	private Map<String, Object> type;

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

	public PayloadVO(PayloadEntity dock, String typeName) {
		BeanUtils.copyProperties(dock, this);
		this.customize = JSONObject.parseObject(dock.getCustomize());
		Map<String, Object> map = new HashMap<>();
		map.put("typeName", typeName);
		map.put("id", String.valueOf(dock.getType()));
		this.type = map;
	}
}