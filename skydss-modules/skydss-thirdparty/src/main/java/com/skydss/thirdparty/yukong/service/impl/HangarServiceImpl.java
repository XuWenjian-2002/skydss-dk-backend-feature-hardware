package com.skydss.thirdparty.yukong.service.impl;

import com.skydss.thirdparty.yukong.domain.model.PlanLineData;
import com.skydss.thirdparty.yukong.domain.request.DjiDroneControlRequest;
import com.skydss.thirdparty.yukong.domain.request.PlanLineRequest;
import com.skydss.thirdparty.yukong.domain.request.UpdateHangarRequest;
import com.skydss.thirdparty.yukong.domain.response.CommonResponse;
import com.skydss.thirdparty.yukong.domain.response.HangarListResponse;
import com.skydss.thirdparty.yukong.exception.BoxServiceException;
import com.skydss.thirdparty.yukong.exception.HangarServiceException;
import com.skydss.thirdparty.yukong.service.HangarService;
import com.skydss.thirdparty.yukong.service.IAuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Objects;

import static com.skydss.thirdparty.yukong.constant.YukongApiConstants.*;

@Service
public class HangarServiceImpl implements HangarService {
    private static final Logger logger = LoggerFactory.getLogger(HangarServiceImpl.class);

    private final WebClient webClient;
    private final IAuthService authService;

    public HangarServiceImpl(WebClient webClient, AuthServiceImpl authService) {
        this.webClient = Objects.requireNonNull(webClient, "WebClient cannot be null");
        this.authService = Objects.requireNonNull(authService, "AuthService cannot be null");
    }

    // ===================== 公共方法封装 =====================

    /**
     * 构建基础 GET 请求（包含 headers）
     */
    private <T> Mono<T> getForObject(Class<T> responseType, String uri, Object... uriVariables) {
        return webClient.get()
                .uri(uri, uriVariables)
                .headers(headers -> {
                    headers.set("x-cid", authService.getAccessToken().companyId() + "");
                    headers.set("x-token", authService.getAccessToken().accessToken());
                })
                .retrieve()
                .bodyToMono(responseType)
                .onErrorMap(ex -> new HangarServiceException("GET from " + uri + " failed: " + ex.getMessage(), ex));
    }

    // ===================== 公共方法封装 =====================

    /**
     * 构建基础 POST 请求（包含 headers）
     */
    private <T> Mono<T> postForObject(Object request, Class<T> responseType, String uri) {
        return webClient.post()
                .uri(uri)
                .headers(headers -> {
                    headers.set("x-cid", authService.getAccessToken().companyId() + "");
                    headers.set("x-token", authService.getAccessToken().accessToken());
                })
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(responseType)
                .onErrorMap(ex -> new BoxServiceException("POST to " + uri + " failed: " + ex.getMessage(), ex));
    }

    /**
     * 统一异常包装器
     */
    private <T> Mono<T> handle(Mono<T> mono, String messagePrefix) {
        return mono.onErrorMap(ex -> new HangarServiceException(messagePrefix + " failed", ex));
    }

    // ===================== 接口实现 =====================

    /**
     * 获取用户名下所有机库的列表信息。
     *
     * @return 返回一个包含机库列表响应数据的 {@link Mono} 流式响应对象
     * @see HangarListResponse
     * @see HangarServiceException
     */
    @Override
    public Mono<HangarListResponse> getHangarList() {
        return handle(
                getForObject(HangarListResponse.class, HANGAR_LIST_URL),
                "Fetching hangar list"
        );
    }

    /**
     * 向指定编号的机库发送控制指令。
     *
     * @param hangarId 机库唯一标识符，不能为空或空字符串
     * @param instructId 指令编号，不能为 null
     * @return 返回一个表示操作结果的通用响应对象 {@link CommonResponse} 的响应流
     * @throws IllegalArgumentException 如果参数校验失败
     * @see CommonResponse
     * @see HangarServiceException
     */
    @Override
    public Mono<CommonResponse> sendHangarCommand(String hangarId, Integer instructId) {
        // 参数校验：hangarId不能为空或空字符串
        if (hangarId == null || hangarId.isEmpty()) {
            throw new IllegalArgumentException("hangarId cannot be empty");
        }
        // 参数校验：instructId不能为null
        if (instructId == null) {
            throw new IllegalArgumentException("instructId cannot be null");
        }

        // 构建并发送GET请求到指定的机库控制接口
        // 使用统一异常处理包装器，前缀用于日志和异常信息标识
        return handle(
                getForObject(CommonResponse.class, HANGAR_COMMAND_URL, hangarId, instructId),
                "Sending command to hangarId=" + hangarId + ", instructId=" + instructId
        );
    }

    /**
     * 规划机场航线。
     *
     * @param planLineData 航线数据（ProtoBuf格式）
     * @param taskOutId 第三方平台任务编号（可为空）
     * @return 返回一个表示操作结果的通用响应对象 {@link CommonResponse} 的响应流
     * @throws IllegalArgumentException 如果必要参数缺失或无效
     * @see CommonResponse
     * @see HangarServiceException
     */
    @Override
    public Mono<CommonResponse> planHangarLine(PlanLineData planLineData, String taskOutId) {

        // 参数校验
        if (planLineData == null) {
            throw new IllegalArgumentException("lineData cannot be empty");
        }
//        String lineDataBase64 = Base64.getEncoder().encodeToString(planLineData.toByteArray());

        // 构造请求体
        PlanLineRequest request = new PlanLineRequest("", taskOutId);

        // 使用 postForObject 方法发起 POST 请求
        return handle(
                postForObject(request, CommonResponse.class, HANGAR_LINE_URL),
                "Planning hangar line"
        );
    }

    /**
     * 修改机库信息。
     *
     * @param request 包含所有更新字段的请求对象
     * @return 返回操作结果的通用响应对象
     * @throws IllegalArgumentException 如果必要参数缺失或无效
     */
    @Override
    public Mono<CommonResponse> updateHangarInfo(UpdateHangarRequest request) {
        // 参数校验：hangarId 必须存在
        if (request.getHangarId() == null || request.getHangarId().isEmpty()) {
            throw new IllegalArgumentException("hangarId cannot be empty");
        }

        return handle(
                postForObject(request, CommonResponse.class, HANGAR_UPDATE_URL),
                "Updating hangar info for hangarId=" + request.getHangarId()
        );
    }

    /**
     * 获取舱外视频地址。
     *
     * @param hangarId 机库编号
     * @param type     视频类型：rtmp | rtc | flv
     * @return 返回视频地址字符串
     * @throws IllegalArgumentException 如果参数校验失败
     */
    @Override
    public String getOutVideoUrl(String hangarId, String type) {
        Mono<CommonResponse> responseMono = handle(
                doGetVideoUrl(HANGAR_VIDEO_OUT_URL, hangarId, type),
                "Fetching out video URL for hangarId=" + hangarId + ", type=" + type
        );
        return responseMono.block().getContent();
    }

    /**
     * 获取舱内视频地址（注意：大疆机场和换电机场无舱内视频）。
     *
     * @param hangarId 机库编号
     * @param type     视频类型：rtmp | rtc | flv
     * @return 返回视频地址字符串
     * @throws IllegalArgumentException 如果参数校验失败
     */
    @Override
    public String getInVideoUrl(String hangarId, String type) {
        Mono<CommonResponse> responseMono = handle(
                doGetVideoUrl(HANGAR_VIDEO_IN_URL, hangarId, type),
                "Fetching in video URL for hangarId=" + hangarId + ", type=" + type
        );

        return responseMono.block().getContent();
    }

    // 私有方法：封装获取视频地址的基础逻辑
    private Mono<CommonResponse> doGetVideoUrl(String baseUrl, String hangarId, String type) {
        if (hangarId == null || hangarId.isEmpty()) {
            throw new IllegalArgumentException("hangarId cannot be empty");
        }
        if (type == null || (!type.equals("rtmp") && !type.equals("rtc") && !type.equals("flv"))) {
            throw new IllegalArgumentException("type must be one of: rtmp, rtc, flv");
        }

        return getForObject(CommonResponse.class, baseUrl, hangarId, type);
    }

    /**
     * 暂停、恢复或结束机场航线。
     *
     * @param deviceSn   机场编号或云盒编号
     * @param actionId   动作编号：1-暂停 | 2-恢复 | 3-结束
     * @return 返回操作结果的通用响应对象
     * @throws IllegalArgumentException 如果参数校验失败
     */
    @Override
    public Mono<CommonResponse> controlHangarLine(String deviceSn, Integer actionId) {
        if (deviceSn == null || deviceSn.isEmpty()) {
            throw new IllegalArgumentException("deviceSn cannot be empty");
        }
        if (actionId == null || (actionId < 1 || actionId > 3)) {
            throw new IllegalArgumentException("actionId must be 1 (pause), 2 (resume) or 3 (end)");
        }

        return handle(
                getForObject(CommonResponse.class, HANGAR_LINE_CONTROL_URL, deviceSn, actionId),
                "Controlling hangar line for deviceSn=" + deviceSn + ", actionId=" + actionId
        );
    }

    /**
     * 获取机场无人机视频（仅限大疆机场）。
     *
     * @param hangarId 机库编号
     * @param type     视频类型：rtmp | rtc | flv
     * @return 返回包含视频地址的通用响应对象
     * @throws IllegalArgumentException 如果参数校验失败
     */
    @Override
    public Mono<String> getDroneVideoUrl(String hangarId, String type) {
        if (hangarId == null || hangarId.isEmpty()) {
            throw new IllegalArgumentException("hangarId cannot be empty");
        }
        if (type == null || (!type.equals("rtmp") && !type.equals("rtc") && !type.equals("flv"))) {
            throw new IllegalArgumentException("type must be one of: rtmp, rtc, flv");
        }

        return handle(
                getForObject(String.class, HANGAR_VIDEO_DRONE_URL, hangarId, type),
                "Fetching drone video URL for hangarId=" + hangarId + ", type=" + type
        );
    }

    /**
     * 向大疆机场发送无人机控制指令（如一键起飞）。
     *
     * @param request 包含所有控制参数的请求对象
     * @return 返回操作结果的通用响应对象
     * @throws IllegalArgumentException 如果参数校验失败
     */
    @Override
    public Mono<CommonResponse> sendDjiDroneCommand(DjiDroneControlRequest request) {
        if (request == null || request.getHangarId() == null || request.getHangarId().isEmpty()) {
            throw new IllegalArgumentException("hangarId cannot be empty");
        }
        if (request.getParams() == null) {
            throw new IllegalArgumentException("params cannot be null");
        }

        return handle(
                postForObject(request, CommonResponse.class, HANGAR_DJI_COMMAND_URL),
                "Sending DJI drone command to hangarId=" + request.getHangarId()
        );
    }

}
