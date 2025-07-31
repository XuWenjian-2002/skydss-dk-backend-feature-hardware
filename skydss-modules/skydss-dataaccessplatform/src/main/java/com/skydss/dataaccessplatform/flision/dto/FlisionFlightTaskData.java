package com.skydss.dataaccessplatform.flision.dto;

import com.skydss.dataaccessplatform.flision.entity.FlisionFlightTask;
import lombok.Data;

import java.util.List;

/**
 * @author: liyuanmin
 * @Date: 2024-11-21-17:46
 */
@Data
public class FlisionFlightTaskData {
    private List<FlisionFlightTask> content;
    private int totalElements;

}
