package com.skydss.dataaccess.dji.control.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * JwtAclDTO类用于封装JWT中携带的访问控制列表（ACL）信息
 * 它包含了订阅者（sub）、发布者（pub）和所有者（all）的标识列表
 * 这些信息用于在系统中进行权限验证和访问控制
 * @author sean
 * @version 1.3
 * @date 2023/1/12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JwtAclDTO {

    /**
     * 存储订阅者（Subscriber）的标识列表
     * 例如，这些标识可以是用户ID或角色名称，用于标识具有订阅权限的实体
     */
    private List<String> sub;

    /**
     * 存储发布者（Publisher）的标识列表
     * 例如，这些标识可以是用户ID或角色名称，用于标识具有发布权限的实体
     */
    private List<String> pub;

    /**
     * 存储所有者（All）的标识列表
     * 这通常包括了订阅者和发布者的标识，以及可能的其他实体标识
     * 用于标识具有访问资源所有权限的实体
     */
    private List<String> all;
}

