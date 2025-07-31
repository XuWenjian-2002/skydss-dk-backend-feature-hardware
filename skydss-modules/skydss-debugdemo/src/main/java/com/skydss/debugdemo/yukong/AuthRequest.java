package com.skydss.debugdemo.yukong;
import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthRequest {
    @JsonProperty("accessKeyId")
    private String accessKeyId;
    @JsonProperty("encryptStr")
    private String encryptStr;
    @JsonProperty("timeStamp")
    private long timeStamp;

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId) {
        this.accessKeyId = accessKeyId;
    }

    public String getEncryptStr() {
        return encryptStr;
    }

    public void setEncryptStr(String encryptStr) {
        this.encryptStr = encryptStr;
    }

    public long getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(long timeStamp) {
        this.timeStamp = timeStamp;
    }
}