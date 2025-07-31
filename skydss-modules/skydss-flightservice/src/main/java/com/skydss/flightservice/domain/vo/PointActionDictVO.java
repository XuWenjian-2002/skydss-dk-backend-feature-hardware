package com.skydss.flightservice.domain.vo;

import com.skydss.common.core.utils.bean.BeanUtils;
import com.skydss.flightservice.domain.entity.PointActionDictEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class PointActionDictVO {
    @Schema(description = "唯一标识")
    private Integer id;

    @Schema(description = "类型编号")
    private Integer typeCode;

    @Schema(description = "类型名称")
    private String typeName;

    @Schema(description = "参数名称")
    private String paramName;

    @Schema(description = "参数描述")
    private String paramDesc;

    @Schema(description = "最小值")
    private Double minValue;

    @Schema(description = "最大值")
    private Double maxValue;

    public PointActionDictVO(PointActionDictEntity pointActionDictEntity) {
        BeanUtils.copyProperties(pointActionDictEntity, this);
    }
}
