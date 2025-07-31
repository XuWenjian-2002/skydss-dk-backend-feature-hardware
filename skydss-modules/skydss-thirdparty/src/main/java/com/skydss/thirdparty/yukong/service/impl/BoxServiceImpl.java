package com.skydss.thirdparty.yukong.service.impl;

import com.skydss.thirdparty.yukong.domain.BoxSettings;
import com.skydss.thirdparty.yukong.domain.request.FlightHistoryRequest;
import com.skydss.thirdparty.yukong.domain.request.GetTaskPhotosRequest;
import com.skydss.thirdparty.yukong.domain.request.UpdateLiveRequest;
import com.skydss.thirdparty.yukong.domain.response.*;
import com.skydss.thirdparty.yukong.exception.BoxServiceException;
import com.skydss.thirdparty.yukong.service.IAuthService;
import com.skydss.thirdparty.yukong.service.IBoxService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Objects;

import static com.skydss.thirdparty.yukong.constant.YukongApiConstants.*;

@Service
public class BoxServiceImpl implements IBoxService {
    private static final Logger logger = LoggerFactory.getLogger(BoxServiceImpl.class);

    private final WebClient webClient;
    private final IAuthService authService;

    public BoxServiceImpl(WebClient webClient, AuthServiceImpl authService) {
        this.webClient = Objects.requireNonNull(webClient, "WebClient cannot be null");
        this.authService = Objects.requireNonNull(authService, "AuthService cannot be null");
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
                .onErrorMap(ex -> new BoxServiceException("GET from " + uri + " failed: " + ex.getMessage(), ex));
    }

    /**
     * 统一异常包装器
     */
    private <T> Mono<T> handle(Mono<T> mono, String messagePrefix) {
        return mono.onErrorMap(ex -> new BoxServiceException(messagePrefix + " failed", ex));
    }

    // ===================== 接口实现 =====================

    /**
     * 获取云盒列表
     *
     * @return 返回一个Mono(BoxListResponse)对象，包含盒子列表信息
     */
    @Override
    public Mono<BoxListResponse> getBoxList() {
        return handle(getForObject(BoxListResponse.class, BOX_LIST_URL), "Fetching box list");
    }

    /**
     * 修改云盒设置
     *
     * @param boxSn    盒子序列号，用于标识特定的盒子，不能为空或空字符串
     * @param settings 盒子设置信息，不能为空
     * @return 返回一个Mono(CommonResponse)对象，包含更新操作的结果信息
     * <p>
     * 此方法首先校验boxSn参数是否为空或空字符串，然后执行更新操作
     */
    @Override
    public Mono<CommonResponse> updateBoxSettings(String boxSn, BoxSettings settings) {
        Objects.requireNonNull(boxSn, "boxSn cannot be null");
        if (boxSn.isEmpty()) throw new IllegalArgumentException("boxSn cannot be empty");

        return handle(postForObject(settings, CommonResponse.class, BOX_UPDATE_URL),
                "Updating box settings for boxSn=" + boxSn);
    }

    /**
     * 获取飞行历史
     *
     * @param request 飞行历史请求对象，包含查询飞行历史的参数
     * @return 返回一个Mono(FlightHistoryResponse)对象，包含飞行历史记录信息
     */
    @Override
    public Mono<FlightHistoryResponse> getFlightHistory(FlightHistoryRequest request) {
        return handle(postForObject(request, FlightHistoryResponse.class, BOX_HISTORY_URL),
                "Fetching flight history");
    }

    /**
     * 修改推流地址
     *
     * @param boxSn   盒子序列号，用于标识特定的盒子，不能为空或空字符串
     * @param pushUrl 直播推流地址，不能为空或空字符串
     * @return 返回一个Mono(CommonResponse)对象，包含更新操作的结果信息
     * <p>
     * 此方法首先校验boxSn和pushUrl参数是否为空或空字符串，然后执行更新操作
     */
    @Override
    public Mono<CommonResponse> updateLivePushUrl(String boxSn, String pushUrl) {
        Objects.requireNonNull(boxSn, "boxSn cannot be null");
        if (boxSn.isEmpty()) throw new IllegalArgumentException("boxSn cannot be empty");
        if (pushUrl == null || pushUrl.isEmpty()) throw new IllegalArgumentException("pushUrl cannot be empty");

        UpdateLiveRequest request = new UpdateLiveRequest(boxSn, pushUrl);
        return handle(postForObject(request, CommonResponse.class, UPDATE_LIVE_URL),
                "Updating live push URL for boxSn=" + boxSn);
    }

    /**
     * 开始直播推流
     *
     * @param boxSn 盒子序列号，用于标识特定的盒子，不能为空或空字符串
     * @return 返回一个Mono(CommonResponse)对象，包含启动直播流操作的结果信息
     * <p>
     * 此方法首先校验boxSn参数是否为空或空字符串，然后执行启动直播流操作
     */
    @Override
    public Mono<CommonResponse> startLiveStream(String boxSn) {
        Objects.requireNonNull(boxSn, "boxSn cannot be null");
        if (boxSn.isEmpty()) throw new IllegalArgumentException("boxSn cannot be empty");

        return handle(getForObject(CommonResponse.class, START_LIVE_URL, boxSn),
                "Starting live stream for boxSn=" + boxSn);
    }

    /**
     * 结束直播推流
     *
     * @param boxSn 盒子序列号，用于标识特定的盒子，不能为空或空字符串
     * @return 返回一个Mono(CommonResponse)对象，包含停止直播流操作的结果信息
     * <p>
     * 此方法首先校验boxSn参数是否为空或空字符串，然后执行停止直播流操作
     */
    @Override
    public Mono<CommonResponse> stopLiveStream(String boxSn) {
        Objects.requireNonNull(boxSn, "boxSn cannot be null");
        if (boxSn.isEmpty()) throw new IllegalArgumentException("boxSn cannot be empty");

        return handle(getForObject(CommonResponse.class, STOP_LIVE_URL, boxSn),
                "Stopping live stream for boxSn=" + boxSn);
    }

    /**
     * 获取直播地址
     *
     * @param boxSn 盒子序列号，用于标识特定的盒子，不能为空或空字符串
     * @return 返回一个Mono(LivePullUrlResponse)对象，包含直播拉流地址信息
     * <p>
     * 此方法首先校验boxSn参数是否为空或空字符串，然后执行获取直播拉流地址操作
     */
    @Override
    public Mono<LivePullUrlResponse> getLivePullUrl(String boxSn) {
        Objects.requireNonNull(boxSn, "boxSn cannot be null");
        if (boxSn.isEmpty()) throw new IllegalArgumentException("boxSn cannot be empty");

        return handle(getForObject(LivePullUrlResponse.class, PULL_URL, boxSn),
                "Fetching pull URLs for boxSn=" + boxSn);
    }

    /**
     * 获取任务照片
     *
     * @param taskId    任务ID，必须大于0
     * @param pageIndex 页码索引，用于分页查询
     * @param pageSize  每页大小，用于分页查询
     * @return 返回一个Mono(PhotoListResponse)对象，包含任务照片列表信息
     * <p>
     * 此方法首先校验taskId参数是否大于0，然后执行获取任务照片列表操作
     */
    @Override
    public Mono<PhotoListResponse> getTaskPhotos(long taskId, int pageIndex, int pageSize) {
        if (taskId <= 0) throw new IllegalArgumentException("taskId must be greater than 0");

        GetTaskPhotosRequest request = new GetTaskPhotosRequest(taskId, pageIndex, pageSize);
        return handle(postForObject(request, PhotoListResponse.class, PHOTOS_URL),
                "Fetching photos for taskId=" + taskId);
    }

}
