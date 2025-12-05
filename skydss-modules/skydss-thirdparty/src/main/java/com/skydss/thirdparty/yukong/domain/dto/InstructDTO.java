package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

/**
 * 指令DTO - 表示机场/机库可执行的指令
 */
@Data
public class InstructDTO {
    private int instructId; // 指令号
    private String instructName; // 指令名称

    // Getters and Setters
}