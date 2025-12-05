package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

/**
 * 大疆无人机控制参数 DTO
 */
@Data
public class DjiDroneControlParamsDto {

    /* 目标点纬度（WGS84） */
    private double targetLatitude;

    /* 目标点经度（WGS84） */
    private double targetLongitude;

    /* 目标点高度，海拔高的绝对值。WGS84。到点后默认行为：悬停 */
    private float targetHeight;

    /* 安全起飞高度，相对(机场)起飞点的高度 */
    private float securityTakeoffHeight;

    /* 返航模式设置值 {"0":"智能高度","1":"设定高度"} */
    private int rthMode;

    /* 返航高度，相对(机场)起飞点的高度 */
    private int rthAltitude;

    /* 遥控器失控动作{"0":"悬停","1":"着陆(降落)","2":"返航"} */
    private int rcLostAction;

    /* 指点飞行失控动作{"0":"继续执行指点飞行任务","1":"退出指点飞行任务，执行普通失控行为"} */
    private int commanderModeLostAction;

    /* 指点飞行模式设置值 {"0":"智能高度飞行","1":"设定高度飞行"} */
    private int commanderFlightMode;

    /* 指点飞行高度 {"max":3000,"min":2,"step":0.1,"unit_name":"米 / m"} */
    private float commanderFlightHeight;

    /* 最大速度{"max":15,"min":1,"unit_name":"米每秒 / m/s"} */
    private int maxSpeed;
}
