package com.skydss.dataaccess.component.websocket.service.impl;

import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.component.websocket.config.MyConcurrentWebSocketSession;
import com.skydss.dataaccess.component.websocket.service.IWebSocketManageService;
import com.skydss.dataaccess.dji.manage.model.enums.UserTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * WebSocket 会话管理实现类，用于管理客户端连接、存储和查询 WebSocket 会话信息。
 * 使用本地缓存（ConcurrentHashMap）与 Redis 结合的方式进行会话管理。
 */
@Slf4j
@Service
public class WebSocketManageServiceImpl implements IWebSocketManageService {

    @Autowired
    private DjiRedisService djiRedisService;

    /**
     * 本地缓存所有活跃的 WebSocket 会话，以 sessionId 为键。
     */
    private static final ConcurrentHashMap<String, MyConcurrentWebSocketSession> SESSIONS = new ConcurrentHashMap<>(16);

    /**
     * 添加一个新的 WebSocket 会话到系统中，并同步保存到 Redis。
     *
     * @param key 格式为 "{workspaceId}/{userType}/{userId}" 的字符串，表示会话的标识符
     * @param val 要添加的 WebSocket 会话对象
     */
    @Override
    public void put(String key, MyConcurrentWebSocketSession val) {
        String[] name = key.split("/");
        if (name.length != 3) {
            log.debug("The key is out of format. [{workspaceId}/{userType}/{userId}]");
            return;
        }
        String sessionId = val.getId();
        String workspaceKey = RedisConst.WEBSOCKET_PREFIX + name[0];
        String userTypeKey = RedisConst.WEBSOCKET_PREFIX + UserTypeEnum.find(Integer.parseInt(name[1])).getDesc();
        // 存储会话到 Redis 的工作空间映射表
        djiRedisService.setCacheMapValue(workspaceKey, sessionId, name[2]);
        // 存储会话到 Redis 的用户类型映射表
        djiRedisService.setCacheMapValue(userTypeKey, sessionId, name[2]);
        // 存储会话到本地缓存
        SESSIONS.put(sessionId, val);
        // 设置 Redis 键的过期时间
        djiRedisService.expire(workspaceKey, RedisConst.WEBSOCKET_ALIVE_SECOND);
        djiRedisService.expire(userTypeKey, RedisConst.WEBSOCKET_ALIVE_SECOND);
    }

    @Override
    public void remove(String key, String sessionId) {
        String[] name = key.split("/");
        if (name.length != 3) {
            log.debug("The key is out of format. [{workspaceId}/{userType}/{userId}]");
            return;
        }
        djiRedisService.hashDel(RedisConst.WEBSOCKET_PREFIX + name[0], new String[] {sessionId});
        djiRedisService.hashDel(RedisConst.WEBSOCKET_PREFIX + UserTypeEnum.find(Integer.parseInt(name[1])).getDesc(), new String[] {sessionId});
        SESSIONS.remove(sessionId);
    }

    @Override
    public Collection<MyConcurrentWebSocketSession> getValueWithWorkspace(String workspaceId) {
        if (!StringUtils.hasText(workspaceId)) {
            return Collections.emptySet();
        }
        String key = RedisConst.WEBSOCKET_PREFIX + workspaceId;

        return djiRedisService.getCacheSet(key)
                .stream()
                .map(SESSIONS::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    @Override
    public Collection<MyConcurrentWebSocketSession> getValueWithWorkspaceAndUserType(String workspaceId, Integer userType) {
        String key = RedisConst.WEBSOCKET_PREFIX + UserTypeEnum.find(userType).getDesc();
        return djiRedisService.getCacheSet(key)
                .stream()
                .map(SESSIONS::get)
                .filter(getValueWithWorkspace(workspaceId)::contains)
                .collect(Collectors.toSet());
    }

    @Override
    public Long getConnectedCount() {
        return SESSIONS.mappingCount();
    }
}
