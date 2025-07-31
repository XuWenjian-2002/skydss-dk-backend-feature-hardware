package com.skydss.thirdparty.yukong.service.impl;

import com.skydss.thirdparty.yukong.domain.dto.UpdateTemplateDto;
import com.skydss.thirdparty.yukong.domain.request.AddTemplateRequest;
import com.skydss.thirdparty.yukong.domain.request.TemplateListRequest;
import com.skydss.thirdparty.yukong.domain.response.AddTemplateResponse;
import com.skydss.thirdparty.yukong.domain.response.CommonResponse;
import com.skydss.thirdparty.yukong.domain.response.LineTemplateListResponse;
import com.skydss.thirdparty.yukong.exception.BoxServiceException;
import com.skydss.thirdparty.yukong.exception.HangarServiceException;
import com.skydss.thirdparty.yukong.service.IAuthService;
import com.skydss.thirdparty.yukong.service.ILineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import static com.skydss.thirdparty.yukong.constant.YukongApiConstants.*;

@Service
public class LineServiceImpl implements ILineService {
    private static final Logger logger = LoggerFactory.getLogger(LineServiceImpl.class);


    private final WebClient webClient;
    private final IAuthService authService;

    public LineServiceImpl(WebClient webClient, AuthServiceImpl authService) {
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

    /**
     * 航线转换：KMZ 文件转为 Protobuf 格式。
     *
     * @param kmzFile base64 编码后的 KMZ 文件内容（最大 10MB）
     * @return 返回 Base64 编码后的 Protobuf 数据
     * @throws IllegalArgumentException 如果参数缺失或不合法
     */
    @Override
    public Mono<String> convertKmzToProtobuf(String kmzFile) {
        if (kmzFile == null || kmzFile.isEmpty()) {
            throw new IllegalArgumentException("kmzFile cannot be empty");
        }
        Map<String, String> requestBody = Collections.singletonMap("kmzFile", kmzFile);
        return handle(
                postForObject(requestBody, String.class, KMZ_CONVERT_URL),
                "Converting KMZ to protobuf"
        );
    }

    /**
     * 新增航线模板。
     *
     * @param request 包含航线模板相关信息的请求对象
     * @return 返回操作结果的通用响应对象
     * @throws IllegalArgumentException 如果必要参数缺失或无效
     */
    @Override
    public Mono<AddTemplateResponse> addFlightTemplate(AddTemplateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request cannot be null");
        }
        if (request.getTemplateName() == null || request.getTemplateName().isEmpty()) {
            throw new IllegalArgumentException("templateName cannot be empty");
        }
        if (request.getTemplateData() == null || request.getTemplateData().isEmpty()) {
            throw new IllegalArgumentException("templateData cannot be empty");
        }
        return handle(
                postForObject(request, AddTemplateResponse.class, HANGAR_TEMPLATE_ADD_URL),
                "Adding flight template for hangarId=" + (request.getHangarId() != null ? request.getHangarId() : "N/A")
        );
    }

    /**
     * 修改航线模板。
     *
     * @param updateTemplateDto
     * @return 返回操作结果的通用响应对象
     * @throws IllegalArgumentException 如果必要参数缺失或无效
     */
    @Override
    public Mono<String> updateFlightTemplate(UpdateTemplateDto updateTemplateDto) {
        // 校验 templateId 必须大于 0
        if (updateTemplateDto.getTemplateId() <= 0) {
            throw new IllegalArgumentException("templateId must be greater than 0");
        }

        return handle(
                postForObject(updateTemplateDto, String.class, HANGAR_TEMPLATE_UPDATE_URL),
                "Updating flight template for templateId=" + updateTemplateDto.getTemplateId()
        );
    }

    /**
     * 删除航线模板。
     *
     * @param templateId 航线模板编号，必须大于 0
     * @return 返回操作结果的响应字符串（如 "success"）
     * @throws IllegalArgumentException 如果参数校验失败
     */
    @Override
    public Mono<String> deleteFlightTemplate(int templateId) {
        // 参数校验：templateId 必须大于 0
        if (templateId <= 0) {
            throw new IllegalArgumentException("templateId must be greater than 0");
        }

        // 构建请求 URL 并调用 getForObject
        String uri = HANGAR_TEMPLATE_DELETE_URL; // "/eapi/template/delete/{templateId}"
        return handle(
                getForObject(String.class, uri, templateId),
                "Deleting flight template for templateId=" + templateId
        );
    }

    /**
     * 获取航线模板列表。
     *
     * @param request 包含分页和筛选条件的请求对象
     * @return 返回操作结果的通用响应对象，包含模板列表数据
     * @throws IllegalArgumentException 如果参数非法（如页码小于1）
     */
    @Override
    public Mono<LineTemplateListResponse> getFlightTemplateList(TemplateListRequest request) {
        if (request == null) {
            request = new TemplateListRequest(); // 默认值处理
        }

        // 校验分页参数
        if (request.getPageIndex() == null || request.getPageIndex() < 1) {
            request.setPageIndex(1);
        }
        if (request.getPageSize() == null || request.getPageSize() < 1) {
            request.setPageSize(15);
        }

        return handle(
                postForObject(request, LineTemplateListResponse.class, HANGAR_TEMPLATE_LIST_URL),
                "Fetching flight template list"
        );
    }

    /**
     * 立即执行指定的航线模板。
     *
     * @param templateId 模板编号（必须大于 0）
     * @param deviceSn   机场编号或云盒编号（不能为空）
     * @param taskOutId  第三方平台任务编号（可为空）
     * @return 返回操作结果的响应字符串（如 "success"）
     * @throws IllegalArgumentException 如果必要参数缺失或不合法
     */
    @Override
    public Mono<String> executeFlightTemplate(int templateId, String deviceSn, String taskOutId) {
        // 参数校验
        if (templateId <= 0) {
            throw new IllegalArgumentException("templateId must be greater than 0");
        }
        if (deviceSn == null || deviceSn.isEmpty()) {
            throw new IllegalArgumentException("deviceSn cannot be empty");
        }

        // 构建请求体
        Map<String, Object> requestBody = Map.of(
                "templateId", templateId,
                "deviceSn", deviceSn,
                "taskOutId", taskOutId
        );

        return handle(
                postForObject(requestBody, String.class, HANGAR_TEMPLATE_EXECUTE_URL),
                "Executing flight template for templateId=" + templateId + " on deviceSn=" + deviceSn
        );
    }

    /**
     * 获取云盒或机场的当前航线。
     *
     * @param deviceSn 云盒或机场编号（不能为空）
     * @return 返回 Base64 编码后的航线 PB 数据
     * @throws IllegalArgumentException 如果参数缺失或不合法
     */
    @Override
    public Mono<CommonResponse> getCurrentLine(String deviceSn) {
        if (deviceSn == null || deviceSn.isEmpty()) {
            throw new IllegalArgumentException("deviceSn cannot be empty");
        }

        return handle(
                getForObject(CommonResponse.class, CURRENT_LINE_URL, deviceSn),
                "Fetching current line for deviceSn=" + deviceSn
        );
    }

}