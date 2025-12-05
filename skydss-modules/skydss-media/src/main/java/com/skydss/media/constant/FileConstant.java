package com.skydss.media.constant;

/**
 * 文件模块常量类
 * Created by RubinChu on 2021/1/22 下午 4:11
 */
public class FileConstant {

    public static final String CN_LEFT_PARENTHESES_STR = "（";

    public static final String CN_RIGHT_PARENTHESES_STR = "）";

    public static final String POINT_STR = ".";

    public static final String SLASH = "/";

    /**
     * 所有文件类型查询标识
     */
    public static final String ALL_FILE_TYPE = "-1";

    /**
     * 是否是文件夹枚举类
     */
    public enum FolderFlagEnum {
        NO(0),
        YES(1);

        FolderFlagEnum(Integer code) {
            this.code = code;
        }

        private Integer code;

        public Integer getCode() {
            return code;
        }
    }

    /**
     * 是否删除
     */
    public enum DelFlagEnum {
        NO(0),
        YES(1);

        DelFlagEnum(Integer code) {
            this.code = code;
        }

        private Integer code;

        public Integer getCode() {
            return code;
        }
    }

}
