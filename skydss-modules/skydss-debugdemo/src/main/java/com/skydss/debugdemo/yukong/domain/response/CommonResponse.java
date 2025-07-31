package com.skydss.debugdemo.yukong.domain.response;

public class CommonResponse<T> {
    private int state;
    private T content;

    // Getter and Setter 方法
    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public T getContent() {
        return content;
    }

    public void setContent(T content) {
        this.content = content;
    }

    // 可选：添加 success 工厂方法
    public static <T> CommonResponse<T> success(T data) {
        CommonResponse<T> response = new CommonResponse<>();
        response.setState(0);
        response.setContent(data);
        return response;
    }
}