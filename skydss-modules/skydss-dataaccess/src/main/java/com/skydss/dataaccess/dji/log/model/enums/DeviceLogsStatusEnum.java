package com.skydss.dataaccess.dji.log.model.enums;

import com.dji.sdk.cloudapi.log.FileUploadStatusEnum;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

/**
 * @version 1.2
 */
/**
 * 设备日志状态枚举类，用于表示设备日志的上传状态
 * 该枚举类定义了日志上传过程中的各种状态，包括上传中、完成、取消、失败和未知状态
 */
@Getter
public enum DeviceLogsStatusEnum {

    /**
     * 上传中的状态
     * 包括文件拉取、压缩、上传、进行中和暂停等子状态
     */
    UPLOADING(1, FileUploadStatusEnum.FILE_PULL, FileUploadStatusEnum.FILE_ZIP,
            FileUploadStatusEnum.FILE_UPLOADING, FileUploadStatusEnum.IN_PROGRESS, FileUploadStatusEnum.PAUSED),

    /**
     * 完成状态
     * 表示文件上传成功
     */
    DONE(2, FileUploadStatusEnum.OK),

    /**
     * 取消状态
     * 表示文件上传被取消
     */
    CANCELED(3, FileUploadStatusEnum.CANCELED),

    /**
     * 失败状态
     * 包括上传失败、被拒绝和超时等子状态
     */
    FAILED(4, FileUploadStatusEnum.FAILED, FileUploadStatusEnum.REJECTED, FileUploadStatusEnum.TIMEOUT),

    /**
     * 未知状态
     * 表示无法识别的上传状态
     */
    UNKNOWN(-1);

    // 状态值，用于内部标识不同状态
    int val;

    // 文件上传状态集合，用于映射多个文件上传状态到一个设备日志状态
    HashSet<FileUploadStatusEnum> status;

    /**
     * 构造函数，初始化设备日志状态
     *
     * @param val       状态值，用于内部标识该状态
     * @param status    文件上传状态数组，表示该设备日志状态对应的所有文件上传状态
     */
    DeviceLogsStatusEnum(int val, FileUploadStatusEnum... status) {
        this.status = new HashSet<>();
        Collections.addAll(this.status, status);
        this.val = val;
    }

    /**
     * 根据文件上传状态查找对应的设备日志状态
     *
     * @param status    文件上传状态枚举，用于查找对应的设备日志状态
     * @return          对应的设备日志状态枚举，如果找不到对应状态则返回UNKNOWN
     */
    public static DeviceLogsStatusEnum find(FileUploadStatusEnum status) {
        return Arrays.stream(DeviceLogsStatusEnum.values()).filter(element -> element.status.contains(status)).findAny().orElse(UNKNOWN);
    }
}
