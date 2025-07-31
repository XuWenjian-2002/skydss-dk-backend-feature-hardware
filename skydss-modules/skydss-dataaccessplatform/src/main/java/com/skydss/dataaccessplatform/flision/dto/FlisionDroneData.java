package com.skydss.dataaccessplatform.flision.dto;

import com.skydss.dataaccessplatform.flision.entity.FlisionDrone;
import lombok.Data;

import java.util.List;

/**
 * @author: liyuanmin
 * @Date: 2024-11-21-17:46
 */
@Data
public class FlisionDroneData {
    private List<FlisionDrone> content;
    private int number;
    private int size;
    private String totalElements;

}
