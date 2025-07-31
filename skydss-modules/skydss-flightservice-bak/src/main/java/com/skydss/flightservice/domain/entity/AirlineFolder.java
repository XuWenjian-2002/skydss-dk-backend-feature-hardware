package com.skydss.flightservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper=false)
@Data
@TableName("flight_airline_folder")
public class AirlineFolder  extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "airlinefolder_id", type = IdType.ASSIGN_UUID)
    private String airlineFolderId;

    private String airlineFolderName;

    private Boolean isAiAirline;

    private String airlineFolderIdParentId;
}
