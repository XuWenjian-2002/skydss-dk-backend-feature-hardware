package com.skydss.dataaccessplatform.flision.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * @author: liyuanmin
 * @Date: 2024-11-21-17:43
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlisionDockResponse {
   private int code;
   private FlisionDockData data;

}
