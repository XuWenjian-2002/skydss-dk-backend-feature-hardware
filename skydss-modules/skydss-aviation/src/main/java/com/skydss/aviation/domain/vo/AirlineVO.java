package com.skydss.aviation.domain.vo;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import com.skydss.aviation.domain.entity.AirlineEntity;

import java.time.LocalDateTime;

/**
 *
 * @author yjh 
 * @since 2025-06-24
 */
@Data
public class AirlineVO {

	@Schema(description = "唯一标识")
	private Integer id;

	@Schema(description = "名称")
	private String name;

	@Schema(description = "绝对高度（ASL）：航点高度相对于海拔面/椭球面高度保持不变。相对起飞点高度（ALT）：航点高度相对起飞点高度保持不变。相对地面高度（AGL）：航点高度相对地面高度保持不变。")
	private Object heightMode;

	@Schema(description = "高度")
	private Integer height;

	@Schema(description = "航线元数据")
	private JSONObject metadata;

	@Schema(description = "状态（1正常 0停用）")
	private Integer status;

	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	@Schema(description = "更新时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

	public AirlineVO(AirlineEntity airlineEntity) {
		BeanUtils.copyProperties(airlineEntity, this);
		this.metadata = JSONObject.parseObject(airlineEntity.getMetadata());
	}

}