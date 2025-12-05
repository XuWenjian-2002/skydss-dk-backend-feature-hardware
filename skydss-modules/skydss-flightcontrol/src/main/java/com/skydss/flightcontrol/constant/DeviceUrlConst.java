package com.skydss.flightcontrol.constant;

/**
 * @author yjh
 * @since 2025/7/23
 */
public class DeviceUrlConst {

    /**
     * 机杨
     */
    // 开始任务
    public static final String DOCK_TASK_START = "/dock/control/task/start";
    // 打开舱门
    public static final String DOCK_OPEN = "/dock/control/open";
    // 关闭舱门
    public static final String DOCK_CLOSE = "/dock/control/close";
    // 机库重启
    public static final String DOCK_RESET = "/dock/control/reset";
    // 无人机开机
    public static final String DOCK_DRONE_OPEN = "/dock/control/drone/open";
    // 无人机关机
    public static final String DOCK_DRONE_CLOSE = "/dock/control/drone/close";
    // 启动充电
    public static final String DOCK_CHARGE_OPEN = "/dock/control/charge/open";
    // 结束充电
    public static final String DOCK_CHARGE_CLOSE = "/dock/control/charge/close";
    // 打开调试模式
    public static final String DOCK_DEBUG_OPEN= "/dock/control/debug/open";
    // 关闭调试模式
    public static final String DOCK_DEBUG_CLOSE = "/dock/control/debug/close";
    // 打开补光灯
    public static final String DOCK_LIGHT_OPEN= "/dock/control/light/open";
    // 关闭补光灯
    public static final String DOCK_LIGHT_CLOSE = "/dock/control/light/close";
    // 打开声光报警
    public static final String DOCK_ALARM_OPEN= "/dock/control/alarm/open";
    // 关闭声光报警
    public static final String DOCK_ALARM_CLOSE = "/dock/control/alarm/close";
    // 打开空调(制冷)
    public static final String DOCK_AIR_COLD_OPEN= "/dock/control/air/cold/open";
    // 打开空调(制热)
    public static final String DOCK_AIR_HOT_CLOSE = "/dock/control/air/hot/open";
    // 关闭空调
    public static final String DOCK_AIR_CLOSE = "/dock/control/air/close";
    // 一键返航
    public static final String DOCK_RETURN_HOME = "/dock/control/returnHome";

    /**
     * 无人机
     */
    // 一键起飞
    public static final String DRONE_TAKE_OFF = "/drone/control/takeOff";
    // 指点飞行
    public static final String DRONE_ADVISE = "/drone/control/advise";
    // 航线暂停
    public static final String DRONE_PAUSE = "/drone/control/pause";
    // 航线恢复
    public static final String DRONE_RECOVER = "/drone/control/recover";
    // 返航
    public static final String DRONE_RETURN_HOME = "/drone/control/returnHome";
    // 取消返航
    public static final String DRONE_RETURN_HOME_CANCEL = "/drone/control/returnHomeCancel";
    // 飞行控制权
    public static final String DRONE_POWER_FLY = "/drone/control/power/fly";
    // 载荷控制权
    public static final String DRONE_POWER_LOAD = "/drone/control/power/load";
    // 进入实时控制模式
    public static final String DRONE_ENTER_DIRECTION = "/drone/control/enter/direction";
    // 退出实时控制模式
    public static final String DRONE_EXIT_DIRECTION = "/drone/control/exit/direction";
    // 方向控制
    public static final String DRONE_DIRECTION = "/drone/control/direction";
    // 急停
    public static final String DRONE_URGENT_STOP = "/drone/control/urgent/stop";

    /**
     * 云台
     */
    // 复位
    public static final String GIMBAL_RESET = "/gimbal/control/reset";
    // 退出实时控制模式
    public static final String GIMBAL_EXIT_DIRECTION = "/gimbal/control/exit/direction";
    // 方向控制
    public static final String GIMBAL_DIRECTION = "/gimbal/control/direction";

    /**
     * 相机
     */
    // 模式切换
    public static final String CAMERA_MODE = "/camera/control/mode";
    // 拍照
    public static final String CAMERA_PHOTOS = "/camera/control/photos";
    // 开始录像
    public static final String CAMERA_VIDEO_START = "/camera/control/video/start";
    // 结束录像
    public static final String CAMERA_VIDEO_STOP = "/camera/control/video/stop";
    // 变焦
    public static final String CAMERA_ZOOM = "/camera/control/zoom";
    // 清晰度
    public static final String CAMERA_CLARITY = "/camera/control/clarity";
    // 镜头类型
    public static final String CAMERA_LENS = "/camera/control/lens";
    // 获取相机的设置信息
    public static final String CAMERA_INFO = "/camera/control/info";

    /**
     * 喊话器
     */
    // 文本
    public static final String MEGA_SHOUT = "/megaphone/control/shout";
    // 重新播放
    public static final String MEGA_REPLAY = "/megaphone/control/replay";
    // 停止播放
    public static final String MEGA_STOP = "/megaphone/control/stop";
    // 播放模式
    public static final String MEGA_MODE = "/megaphone/control/mode";
    // 音量
    public static final String MEGA_VOLUME = "/megaphone/control/volume";
    // 语音
    public static final String MEGA_AUDIO = "/megaphone/control/audio";

    /**
     * 显示信息
     */
    // 机场
    public static final String SHOW_DOCK = "/show/control/dock";
    // 无人机
    public static final String SHOW_DRONE = "/show/control/drone";
    // 无人机位置
    public static final String SHOW_DRONE_LOCATION = "/show/control/drone/location";
    // 无人机状态
    public static final String SHOW_DRONE_STATUS = "/show/control/drone/status";
    // 在线设备
    public static final String SHOW_ONLINE_DEVICES = "/show/online/devices";
    // 无人机视频地址
    public static final String SHOW_DRONE_VIDEO_URL = "/drone/video/url";
    // 机场视频地址
    public static final String SHOW_DOCK_VIDEO_URL = "/dock/video/url";
}