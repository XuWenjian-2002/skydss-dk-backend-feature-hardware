package com.skydss.thirdparty.yukong.constant;

/**
 * 云控平台（Yukong）API 接口路径常量类
 * <p>
 * 该类集中定义了与 Yukong 平台交互的所有 RESTful API 路径，
 * 便于统一管理、避免硬编码，并提升代码可读性和可维护性。
 */
public final class YukongApiConstants {

    /**
     * 禁止实例化
     */
    private YukongApiConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // ===== Box 模块相关 API 路径 =====

    /**
     * 获取云盒列表
     */
    public static final String BOX_LIST_URL = "/eapi/box/list";

    /**
     * 更新云盒配置信息
     */
    public static final String BOX_UPDATE_URL = "/eapi/box/update";

    /**
     * 获取飞行历史记录
     */
    public static final String BOX_HISTORY_URL = "/eapi/box/history";

    /**
     * 更新推流地址（RTMP/RTSP）
     */
    public static final String UPDATE_LIVE_URL = "/eapi/update/live";

    /**
     * 开启直播推流
     */
    public static final String START_LIVE_URL = "/eapi/box/openlive/{boxSn}";

    /**
     * 停止直播推流
     */
    public static final String STOP_LIVE_URL = "/eapi/box/closelive/{boxSn}";

    /**
     * 获取拉流地址（RTMP/RTSP/FLV/WebRTC）
     */
    public static final String PULL_URL = "/eapi/box/pullUrl/{boxSn}";

    /**
     * 获取任务照片列表
     */
    public static final String PHOTOS_URL = "/eapi/box/photos";


    // ===== Hangar 模块相关 API 路径 =====

    /**
     * 获取机库列表
     */
    public static final String HANGAR_LIST_URL = "/eapi/hangar/list";

    /**
     * 发送机库控制指令
     */
    public static final String HANGAR_COMMAND_URL = "/eapi/hangar/{hangarId}/{instructId}";

    /**
     * 规划机场航线
     */
    public static final String HANGAR_LINE_URL = "/eapi/hangar/line";

    /**
     * 修改机库信息
     */
    public static final String HANGAR_UPDATE_URL = "/eapi/hangar/update";

    /**
     * 获取舱外视频地址
     */
    public static final String HANGAR_VIDEO_OUT_URL = "/eapi/video/out/{hangarId}/{type}";

    /**
     * 获取舱内视频地址
     */
    public static final String HANGAR_VIDEO_IN_URL = "/eapi/video/in/{hangarId}/{type}";

    /**
     * 暂停或恢复机场航线
     */
    public static final String HANGAR_LINE_CONTROL_URL = "/eapi/line/control/{deviceSn}/{actionId}";

    /**
     * 获取机场无人机视频(限大疆机场)
     */
    public static final String HANGAR_VIDEO_DRONE_URL = "/eapi/video/camera/{hangarId}/{type}";

    /**
     * 发送DJI机场指令
     */
    public static final String HANGAR_DJI_COMMAND_URL = "/eapi/hangar/dji/command";

    /**
     * 航线转换：KMZ 文件转为 Protobuf 格式。
     */
    public static final String KMZ_CONVERT_URL = "/eapi/line/kmz/convert";

    /**
     * 新建航线模板
     */
    public static final String HANGAR_TEMPLATE_ADD_URL = "/eapi/template/add";

    /**
     * 修改航线模板
     */
    public static final String HANGAR_TEMPLATE_UPDATE_URL = "/eapi/template/update";

    /**
     * 删除航线模板
     */
    public static final String HANGAR_TEMPLATE_DELETE_URL = "/eapi/template/delete/{templateId}";

    /**
     * 获取航线模板列表
     */
    public static final String HANGAR_TEMPLATE_LIST_URL = "/eapi/template/list";

    /**
     * 执行航线模板(立即执行)
     */
    public static final String HANGAR_TEMPLATE_EXECUTE_URL = "/eapi/template/execute";

    /**
     * 获取当前航线
     */
    public static final String CURRENT_LINE_URL = "/eapi/current/line/{deviceSn}";




}
