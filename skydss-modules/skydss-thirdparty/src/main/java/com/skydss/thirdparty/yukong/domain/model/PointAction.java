package com.skydss.thirdparty.yukong.domain.model;


import lombok.Data;

/**
 * 航点动作对象
 */
@Data
public class PointAction {
    private final int type; // 类型：1-变焦，2-拍照，3-录像等
    private final float param; // 参数值
    private final int waitTime; // 动作触发后等待时长（秒）
    private final String speakInfo; // 喊话内容（仅在type=13/14时有效）

    public PointAction(int type, float param, int waitTime, String speakInfo) {
        this.type = type;
        this.param = param;
        this.waitTime = waitTime;
        this.speakInfo = speakInfo;
    }
}
