package com.skydss.flightservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-19
 */
@Data
@AllArgsConstructor
@Builder
@TableName("d_img_update")
public class ImgUpdateEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * ID	唯一标识
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 云盒编号
     */
    private String boxSn;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 高度
     */
    private BigDecimal height;

    /**
     * 俯仰角
     */
    private BigDecimal pitch;

    /**
     * 方向角
     */
    private BigDecimal direction;

    /**
     * 任务编号
     */
    private Long taskId;

    /**
     * 1-图片，3-MP4，4-tif
     */
    private Integer type;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 原图大小
     */
    private Long imgSize;

    /**
     * 原图地址
     */
    private String imgUrl;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
