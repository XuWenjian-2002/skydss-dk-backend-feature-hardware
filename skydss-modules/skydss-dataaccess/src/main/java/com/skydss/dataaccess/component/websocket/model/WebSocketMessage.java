package com.skydss.dataaccess.component.websocket.model;

import lombok.Data;

import java.util.HashMap;

@Data
public class WebSocketMessage {
    private String type;
    private Object data;

    public WebSocketMessage(String type, Object data) {
        this.type = type;
        this.data = data;
    }
}
