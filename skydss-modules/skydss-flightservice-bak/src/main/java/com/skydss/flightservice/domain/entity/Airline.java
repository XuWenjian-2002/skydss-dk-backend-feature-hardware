package com.skydss.flightservice.domain.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.skydss.common.core.web.domain.BaseEntity;
import com.skydss.flightservice.domain.entity.wayline.UavRouteReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("flight_airline")
public class Airline extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "airline_id", type = IdType.ASSIGN_UUID)
    private String airlineId;

    @TableField("airline_name")
    private String airlineName;

    private String type;

    private Boolean isLock;

    @TableField(value = "uavRouteReq", typeHandler = JacksonTypeHandler.class)
    private UavRouteReq uavRouteReq;



}
