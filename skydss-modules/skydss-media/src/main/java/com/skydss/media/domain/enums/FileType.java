package com.skydss.media.domain.enums;

public enum FileType {
    // 枚举常量：序号、英文描述
    PHOTO(1, "Photos"),
    VIDEO(2, "Videos"),
    COMPRESS(3, "Compressed"),
    FOLDER(4, "Folder"),
    OTHER(5, "Other");

    private final int code;
    private final String storagePath;

    // 构造方法初始化数值和英文描述
    FileType(int code, String storagePath) {
        this.code = code;
        this.storagePath = storagePath;
    }

    // 获取数值编码
    public int getCode() {
        return code;
    }

    // 获取英文名称
    public String getStoragePath() {
        return storagePath;
    }

    // 根据数值获取枚举实例
    public static FileType fromCode(int code) {
        for (FileType type : FileType.values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid file type code: " + code);
    }
}