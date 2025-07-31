package com.skydss.aviation.domain.form;

import com.alibaba.fastjson2.JSONObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * 航线添加表单
 *
 * @author yjh
 * @since 2025-06-24
 */
@Data
public class AirlineAddForm {

    /**
     * 名称（长度1到100字符之间）
     */
    @Schema(description = "航线名称")
    @Length(min = 1, max = 100, message = "名称长度是1到100字符之间")
    @NotNull(message = "名称不能为空")
    private String name;

    /**
     * 高度模式（绝对高度、相对起飞点高度、相对地面高度）
     */
    @Schema(description = "高度模式")
    private String heightMode;

    /**
     * 航线元数据（JSON字符串格式）
     */
    @Schema(description = "航线元数据")
    @NotNull(message = "元数据不能为空")
    private JSONObject metadata = new JSONObject();

    /**
     * 高度 单位：m
     */
    @Schema(description = "高度")
    @NotNull(message = "高度不能为空")
    private Integer height;

}
