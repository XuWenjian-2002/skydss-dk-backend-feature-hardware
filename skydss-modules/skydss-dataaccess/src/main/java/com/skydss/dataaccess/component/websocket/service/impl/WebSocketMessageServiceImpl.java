package com.skydss.dataaccess.component.websocket.service.impl;

import com.dji.sdk.websocket.WebSocketMessageResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccess.component.websocket.config.MyConcurrentWebSocketSession;
import com.skydss.dataaccess.component.websocket.service.IWebSocketManageService;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.TextMessage;

import java.io.IOException;
import java.util.Collection;
import java.util.Objects;

/**
 * @author sean.zhou
 * @version 0.1
 * @date 2021/11/24
 */
@Service
@Slf4j
public class WebSocketMessageServiceImpl implements IWebSocketMessageService {

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private IWebSocketManageService webSocketManageService;

    @Override
    public void sendMessage(MyConcurrentWebSocketSession session, WebSocketMessageResponse message) {
        if (session == null) {
            return;
        }

        try {
            if (!session.isOpen()) {
                session.close();
                log.debug("This session is closed.");
                return;
            }


            session.sendMessage(new TextMessage(mapper.writeValueAsBytes(message)));
        } catch (IOException e) {
            log.info("Failed to publish the message. {}", message.toString());
            e.printStackTrace();
        }
    }

    /**
     * 向一批 WebSocket 客户端会话批量发送消息。
     *
     * @param sessions 一组 WebSocket 会话对象集合，表示要发送的目标客户端
     * @param message  要发送的 WebSocket 消息体，封装为 WebSocketMessageResponse 对象
     */
    @Override
    public void sendBatch(Collection<MyConcurrentWebSocketSession> sessions, WebSocketMessageResponse message) {
        // 如果会话集合为空，则直接返回，不执行发送操作
        if (sessions.isEmpty()) {
            return;
        }

        try {
            // 将消息对象序列化为 JSON 字节数组，并封装成 TextMessage 发送给前端
            TextMessage data = new TextMessage(mapper.writeValueAsBytes(message));

            // 遍历所有会话，逐个发送消息
            for (MyConcurrentWebSocketSession session : sessions) {
                if (!session.isOpen()) {
                    // 如果会话已关闭，则跳过并关闭该会话
                    session.close();
                    log.debug("This session is closed.");
                    return;
                }
                // 发送消息到当前会话
                session.sendMessage(data);
            }

        } catch (IOException e) {
            // 捕获序列化或发送过程中出现的 IO 异常，并记录日志
            log.info("Failed to publish the message. {}", message.toString());
            e.printStackTrace();
        }
    }


    /**
     * 向指定工作空间中符合条件的客户端批量发送 WebSocket 消息
     *
     * @param workspaceId 工作空间ID，用于标识消息的目标工作空间
     * @param userType    用户类型，可为空。如果不为空，则限定接收消息的用户类型
     * @param bizCode     业务代码，表示消息的业务类型（如设备上线、状态更新等）
     * @param data        要发送的数据内容，可以是任意对象，最终会被序列化为 JSON 发送
     */
    @Override
    public void sendBatch(String workspaceId, Integer userType, String bizCode, Object data) {
        // 校验 workspaceId 是否有效
        if (!StringUtils.hasText(workspaceId)) {
            throw new RuntimeException("Workspace ID does not exist.");
        }

        // 获取目标会话集合：根据 userType 判断是否需要按用户类型筛选会话
        Collection<MyConcurrentWebSocketSession> sessions = Objects.isNull(userType) ?
                webSocketManageService.getValueWithWorkspace(workspaceId) :
                webSocketManageService.getValueWithWorkspaceAndUserType(workspaceId, userType);

        // 构建 WebSocket 响应消息，并调用 sendBatch 方法发送
        this.sendBatch(sessions, new WebSocketMessageResponse()
                .setData(Objects.requireNonNullElse(data, ""))     // 如果 data 为 null，默认空字符串
                .setTimestamp(System.currentTimeMillis())         // 设置当前时间戳
                .setBizCode(bizCode));                            // 设置业务码
    }


    @Override
    public void sendBatch(String workspaceId, String bizCode, Object data) {
        this.sendBatch(workspaceId, null, bizCode, data);
    }
}