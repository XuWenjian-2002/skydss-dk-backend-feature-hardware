package com.skydss.thirdparty.yukong.network;

import lombok.Data;

@Data
public class TcpMessage {
    private short frameHeader;          // 帧头
    private int dataLength;             // 数据长度（不包含帧头和数据长度字段）
    private String boxSn;               // 云盒SN号（15字节）
    private byte command;               // 指令编号
    private byte encryptFlag;           // 加密标志
    private byte action;                // 动作编号
    private byte[] data;                // 消息数据
}