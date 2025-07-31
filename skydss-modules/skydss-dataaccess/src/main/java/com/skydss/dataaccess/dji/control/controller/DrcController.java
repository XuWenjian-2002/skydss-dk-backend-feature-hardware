package com.skydss.dataaccess.dji.control.controller;

import com.dji.sdk.cloudapi.control.DrcModeMqttBroker;
import com.dji.sdk.common.HttpResultResponse;
import com.skydss.dataaccess.common.model.CustomClaim;
import com.skydss.dataaccess.dji.control.model.dto.JwtAclDTO;
import com.skydss.dataaccess.dji.control.model.param.DrcConnectParam;
import com.skydss.dataaccess.dji.control.model.param.DrcModeParam;
import com.skydss.dataaccess.dji.control.service.IDrcService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import static com.skydss.dataaccess.component.AuthInterceptor.TOKEN_CLAIM;
/**
 * @author sean
 * @version 1.3
 * @date 2023/1/11
 */
@RestController
@Slf4j
@RequestMapping("${url.control.prefix}${url.control.version}")
public class DrcController {

    @Autowired
    private IDrcService drcService;

    @PostMapping("/workspaces/{workspace_id}/drc/connect")
    public HttpResultResponse drcConnect(@PathVariable("workspace_id") String workspaceId, HttpServletRequest request, @Valid @RequestBody DrcConnectParam param) {
        CustomClaim claims = (CustomClaim) request.getAttribute(TOKEN_CLAIM);

        DrcModeMqttBroker brokerDTO = drcService.userDrcAuth(workspaceId, claims.getId(), claims.getUsername(), param);
        return HttpResultResponse.success(brokerDTO);
    }

    /**
     * 进入指令飞行控制模式
     * 适用于 DJI Dock、DJI Dock 2、DJI Dock 3
     * @param workspaceId
     * @param param
     * @return
     */
    @PostMapping("/workspaces/{workspace_id}/drc/enter")
    public HttpResultResponse drcEnter(@PathVariable("workspace_id") String workspaceId, @Valid @RequestBody DrcModeParam param) {
        JwtAclDTO acl = drcService.deviceDrcEnter(workspaceId, param);

        return HttpResultResponse.success(acl);
    }

    /**
     * 退出指令飞行控制模式
     * 适用于 DJI Dock、DJI Dock 2、DJI Dock 3
     * @param workspaceId
     * @param param
     * @return
     */
    @PostMapping("/workspaces/{workspace_id}/drc/exit")
    public HttpResultResponse drcExit(@PathVariable("workspace_id") String workspaceId, @Valid @RequestBody DrcModeParam param) {
        drcService.deviceDrcExit(workspaceId, param);

        return HttpResultResponse.success();
    }

}
