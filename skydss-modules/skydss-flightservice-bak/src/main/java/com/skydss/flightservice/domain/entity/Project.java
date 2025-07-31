package com.skydss.flightservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

@EqualsAndHashCode(callSuper=false)
@Data
@TableName("flight_project")
public class Project  extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "project_id", type = IdType.ASSIGN_UUID)
    private String projectId;

    @TableField ("project_name")
    private String projectName;

    @TableField("project_introduction")
    private String projectIntroduction;

    @TableField("status")
    private String status;

    @TableField("tenant_id")
    private String tenantId;

    @TableField("project_work_center_point")
    private Integer projectWorkCenterPoint;

    @TableField("project_weather_blocking")
    private Integer projectWeatherBlocking;


    @TableField("project_share_config")
    private Integer projectShareConfig;



}
