package com.skydss.media.util;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import com.drew.metadata.exif.GpsDirectory;
import com.skydss.media.domain.dto.ImageExifDTO;
import com.skydss.media.domain.enums.FileType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import net.coobird.thumbnailator.Thumbnails;

import java.io.*;
import java.time.ZoneId;
import java.util.Date;

/**
 * 文件工具类
 * Created by RubinChu on 2021/1/22 下午 3:07
 */
public class FileUtil {

    private static final Integer UNIT = 1024;
    private static final String POINT_STR = ".";
    private static final Integer MINUS_ONE_INT = -1;
    private static final String EMPTY_STR = "";

    /**
     * 通过文件名获取文件后缀
     *
     * @param filename
     * @return
     */
    public static String getFileSuffix(String filename) {
        if (StringUtils.isBlank(filename) || (filename.indexOf(POINT_STR) == MINUS_ONE_INT)) {
            return EMPTY_STR;
        }
        return filename.substring(filename.lastIndexOf(POINT_STR)).toLowerCase();
    }

    /**
     * 获取文件扩展名
     *
     * @param suffix
     * @return
     */
    public static String getFileExtName(String suffix) {
        if (StringUtils.isBlank(suffix)) {
            return suffix;
        }
        return suffix.substring(1);
    }

    /**
     * 根据文件后缀获取文件类型
     * @param filename 文件名
     * @return 文件类型（1：图片 2：视频 3：压缩文件）
     */
    public static FileType getFileType(String filename) {
        String suffix = FileUtil.getFileSuffix(filename).toLowerCase();
        if (suffix.matches(".(jpg|jpeg|png|gif|bmp)")) {
            return FileType.PHOTO;
        } else if (suffix.matches(".(mp4|avi|mov|mkv)")) {
            return FileType.VIDEO;
        } else if (suffix.matches(".(zip|rar|7z|tar|gz)")) {
            return FileType.COMPRESS;
        }
        return FileType.OTHER;
    }

    // 解析照片的EXIF信息
    public static ImageExifDTO parseExif(MultipartFile file) throws IOException, ImageProcessingException {
        // 1. 从MultipartFile获取输入流（避免直接读取文件到本地，减少IO开销）
        try (InputStream inputStream = file.getInputStream()) {
            // 2. 读取图片元数据
            Metadata metadata = ImageMetadataReader.readMetadata(inputStream);
            // 3. 初始化返回DTO
            ImageExifDTO exifDTO = new ImageExifDTO();
            // 4. 解析拍摄设备、拍摄时间（从ExifSubIFDDirectory获取）
            ExifSubIFDDirectory exifDir = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
            if (exifDir != null) {
                // 拍摄设备：品牌 + 型号
                String deviceBrand = exifDir.getParent().getString(ExifSubIFDDirectory.TAG_MAKE);
                String deviceModel = exifDir.getParent().getString(ExifSubIFDDirectory.TAG_MODEL);
                exifDTO.setDevice(deviceBrand != null ? deviceBrand + " " + deviceModel : "未知设备");

                // 拍摄时间：优先取原始拍摄时间（DateTimeOriginal），无则取修改时间
                Date shootTime = exifDir.getDate(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL);
                if (shootTime == null) {
                    shootTime = exifDir.getDate(ExifSubIFDDirectory.TAG_DATETIME);
                }
                exifDTO.setShootTime(shootTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
            }

            // 5. 解析位置信息（从GpsDirectory获取）
            GpsDirectory gpsDir = metadata.getFirstDirectoryOfType(GpsDirectory.class);
            if (gpsDir != null) {
                // 经纬度（度分秒格式 → 十进制格式）
                Double latitude = gpsDir.getGeoLocation().getLatitude();
                Double longitude = gpsDir.getGeoLocation().getLongitude();
                exifDTO.setLatitude(latitude);
                exifDTO.setLongitude(longitude);
            }

            return exifDTO;
        }
    }

    /**
     * 生成照片缩略图的工具方法
     */
    public static InputStream generateImageThumbnail(InputStream originalStream) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // 按比例缩放，最大宽高200px
        Thumbnails.of(originalStream)
                .size(200, 200)
                .keepAspectRatio(true)
                .outputFormat("jpg") // 统一输出为jpg（兼容多数格式）
                .toOutputStream(out);
        return new ByteArrayInputStream(out.toByteArray());
    }

}
