package com.skydss.dataaccess.dji.manage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserListDTO {

    private String userId;

    private String username;

    private String workspaceName;

    private String userType;

    private String mqttUsername;

    private String mqttPassword;

    private LocalDateTime createTime;
}
