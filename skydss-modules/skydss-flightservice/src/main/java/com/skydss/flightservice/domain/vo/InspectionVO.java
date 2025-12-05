package com.skydss.flightservice.domain.vo;

import com.alibaba.fastjson2.JSONObject;
import com.skydss.common.core.utils.bean.BeanUtils;
import com.skydss.flightservice.domain.entity.InspectionEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Objects;

@Data
public class InspectionVO {

    @Schema(description = "唯一标识")
    private Integer id;

    @Schema(description = "巡检模版名称")
    private String name;

    @Schema(description = "巡检模版编号")
    private String code;

    @Schema(description = "巡检目标")
    private String objective;

    @Schema(description = "模版数据(JSON)")
    private JSONObject tempData;

    @Schema(description = "状态（1正常 0停用）")
    private Integer status;

    /*@Schema(description = "任务模块")
    private Integer taskModule = 1;*/

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    public InspectionVO(InspectionEntity inspectionEntity) {
        BeanUtils.copyProperties(inspectionEntity, this);
        JSONObject jsonObject = JSONObject.parseObject(inspectionEntity.getTempData());
        if (Objects.nonNull(jsonObject)) {
            jsonObject.put("taskModule", 1);
        }
        this.tempData = jsonObject;
    }

}
