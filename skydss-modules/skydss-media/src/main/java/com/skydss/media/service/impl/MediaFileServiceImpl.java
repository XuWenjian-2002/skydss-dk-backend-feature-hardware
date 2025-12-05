package com.skydss.media.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drew.imaging.ImageProcessingException;
import com.google.common.collect.Lists;
import com.skydss.common.core.exception.ServiceException;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.common.core.utils.bean.BeanUtils;
import com.skydss.media.config.MinioConfig;
import com.skydss.media.constant.FileConstant;
import com.skydss.media.domain.dto.ImageExifDTO;
import com.skydss.media.domain.entity.MediaFileEntity;
import com.skydss.media.domain.enums.FileType;
import com.skydss.media.domain.form.*;
import com.skydss.media.domain.vo.*;
import com.skydss.media.exception.BusinessException;
import com.skydss.media.mapper.MediaFileMapper;
import com.skydss.media.mapper.TaskExecutionPlanMapper;
import com.skydss.media.service.IMediaFileService;
import com.skydss.media.util.FileUtil;
import io.minio.*;
import io.minio.errors.MinioException;
import io.minio.messages.*;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 媒体文件/文件夹表Service实现
 * @author yuejh
 * @since 2025-08-27
 */
@Slf4j
@Service
public class MediaFileServiceImpl extends ServiceImpl<MediaFileMapper, MediaFileEntity> implements IMediaFileService {

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private MinioConfig minioConfig;

    @Autowired
    private TaskExecutionPlanMapper taskExecutionPlanMapper;

    // 注入媒体服务基础地址
    @Value("${media.server.url}")
    private String mediaServerUrl;

    // 注入飞行服务地址（用于更新任务状态）
    @Value("${flightservice.server.url:http://skydss-flightservice}")
    private String flightServiceUrl;

    @Override
    public String createFolder(CreateFolderForm folderForm, Long userId) {
        // 验证父文件夹是否存在
        String checkParentFolder = checkParentFolder(folderForm.getParentId());
        if (checkParentFolder != null) return checkParentFolder;

        // 创建新文件夹
        MediaFileEntity mediaFileEntity = new MediaFileEntity();
        mediaFileEntity.setParentId(folderForm.getParentId());
        mediaFileEntity.setFilename(folderForm.getFolderName());
        mediaFileEntity.setFileType(FileType.FOLDER.getCode());
        mediaFileEntity.setFolderFlag(FileConstant.FolderFlagEnum.YES.getCode()); // 1表示是文件夹
        mediaFileEntity.setDelFlag(FileConstant.DelFlagEnum.NO.getCode()); // 0表示未删除
        mediaFileEntity.setCreateBy(userId);
        mediaFileEntity.setCreateTime(LocalDateTime.now());
        mediaFileEntity.setUpdateBy(userId);
        mediaFileEntity.setUpdateTime(LocalDateTime.now());
        handleDuplicateFileName(mediaFileEntity);

        return this.save(mediaFileEntity) ? "" : "文件夹创建失败";
    }

    @Override
    public String uploadFile(UploadFileForm uploadForm, Long userId) {
        // 验证父文件夹是否存在
        String checkResult = checkParentFolder(uploadForm.getParentId());
        if (checkResult != null){
            return checkResult;
        }
        MultipartFile file = uploadForm.getFile();

        // 验证文件是否为空
        if (file.isEmpty()) {
            return "上传文件内容为空";
        }
        String originalFilename = file.getOriginalFilename();

        FileType fileType = FileUtil.getFileType(originalFilename);

        MediaFileEntity mediaFileEntity = new MediaFileEntity();
        mediaFileEntity.setParentId(uploadForm.getParentId());
        mediaFileEntity.setFilename(file.getOriginalFilename());
        mediaFileEntity.setFileSize(file.getSize());
        mediaFileEntity.setFolderFlag(FileConstant.FolderFlagEnum.NO.getCode()); // 0表示是文件
        mediaFileEntity.setFileType(fileType.getCode()); // 解析文件类型
        mediaFileEntity.setDelFlag(FileConstant.DelFlagEnum.NO.getCode());
        mediaFileEntity.setCreateBy(userId);
        mediaFileEntity.setCreateTime(LocalDateTime.now());
        mediaFileEntity.setUpdateBy(userId);
        mediaFileEntity.setUpdateTime(LocalDateTime.now());
        // 处理文件名重复
        handleDuplicateFileName(mediaFileEntity);
        // 获取图片信息
        getImageExif(fileType, file, mediaFileEntity);

        // 保存文件和缩略图到存储系统
        String storagePath;
        String thumbnailPath;
        try {
            storagePath = saveFileToStorage(file, mediaFileEntity.getFilename(), fileType);
            mediaFileEntity.setStoragePath(storagePath);

            // 保存图片缩略图
            if (fileType == FileType.PHOTO) {
                thumbnailPath = saveThumbnailToStorage(file, mediaFileEntity.getFilename());
                mediaFileEntity.setThumbnailPath(thumbnailPath);
            }

        } catch (Exception e) {
            log.error("文件存储失败", e);
            return "文件存储失败：" + e.getMessage();
        }

        // 保存文件信息到数据库
        return this.save(mediaFileEntity) ? "" : "文件上传失败";
    }

    @Override
    public List<MediaFileVO> getFileList(FileListForm fileListForm) {

        LambdaQueryWrapper<MediaFileEntity> queryWrapper = new LambdaQueryWrapper<>();
        // 只查询未删除的
        queryWrapper.eq(MediaFileEntity::getDelFlag, FileConstant.DelFlagEnum.NO.getCode());

        if (!fileListForm.getGetSubFiles()) {
            // 不查询子文件：直接查指定parentId的直接子节点
            queryWrapper.eq(MediaFileEntity::getParentId, fileListForm.getParentId());
        } else {
            Long targetParentId = fileListForm.getParentId();
            List<Long> allFolderIds = new ArrayList<>();

            // 一次性查询所有有效文件夹（是文件夹且未删除）
            LambdaQueryWrapper<MediaFileEntity> folderQuery = new LambdaQueryWrapper<>();
            folderQuery.eq(MediaFileEntity::getFolderFlag, FileConstant.FolderFlagEnum.YES.getCode())
                    .eq(MediaFileEntity::getDelFlag, FileConstant.DelFlagEnum.NO.getCode());
            List<MediaFileEntity> allFolders = this.list(folderQuery);

            // 构建父ID到子文件夹ID的映射（父ID -> 直接子文件夹ID列表）
            Map<Long, List<Long>> parentToChildrenMap = new HashMap<>();
            for (MediaFileEntity folder : allFolders) {
                Long parentId = folder.getParentId();
                parentToChildrenMap.computeIfAbsent(parentId, k -> new ArrayList<>())
                        .add(folder.getId());
            }

            // 用BFS收集所有子文件夹ID（包括自身）
            Queue<Long> queue = new LinkedList<>();
            queue.add(targetParentId);
            allFolderIds.add(targetParentId); // 先加入自身

            while (!queue.isEmpty()) {
                Long currentFolderId = queue.poll();
                // 获取当前文件夹的直接子文件夹
                List<Long> children = parentToChildrenMap.getOrDefault(currentFolderId, Collections.emptyList());
                for (Long childId : children) {
                    if (!allFolderIds.contains(childId)) { // 避免重复（理论上不会有，保险起见）
                        allFolderIds.add(childId);
                        queue.add(childId); // 继续遍历子文件夹的子节点
                    }
                }
            }

            // 若没有有效文件夹，返回空列表
            if (allFolderIds.isEmpty()) {
                return Lists.newArrayList();
            }

            // 限制查询范围：只查这些文件夹下的文件/文件夹
            queryWrapper.in(MediaFileEntity::getParentId, allFolderIds);

            // 处理文件类型过滤和文件名模糊匹配（保持原逻辑）
            List<Integer> fileTypes = fileListForm.getFileTypes();
            if (fileTypes != null && !fileTypes.isEmpty()) {
                queryWrapper.and(wrapper -> {
                    wrapper.in(MediaFileEntity::getFileType, fileTypes);
                    if (fileTypes.contains(4)) {
                        wrapper.or().eq(MediaFileEntity::getFolderFlag, FileConstant.FolderFlagEnum.YES.getCode());
                    }
                });
            }
            String filename = fileListForm.getFilename();
            if (StringUtils.isNotBlank(filename)) {
                queryWrapper.like(MediaFileEntity::getFilename, filename);
            }

            // 处理日期范围查询（从date数组提取）
            List<LocalDate> dateRange = fileListForm.getDate();
            if (dateRange != null && dateRange.size() == 2) {
                LocalDate startDate = dateRange.get(0);
                LocalDate endDate = dateRange.get(1);

                if (startDate != null) {
                    // 开始日期 → 当天00:00:00
                    LocalDateTime startDateTime = startDate.atStartOfDay();
                    queryWrapper.ge(MediaFileEntity::getCreateTime, startDateTime);
                }
                if (endDate != null) {
                    // 结束日期 → 当天23:59:59
                    LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
                    queryWrapper.le(MediaFileEntity::getCreateTime, endDateTime);
                }
            }
        }
        queryWrapper.orderByDesc(MediaFileEntity::getFolderFlag)
                .orderByAsc(MediaFileEntity::getFilename)
                .orderByDesc(MediaFileEntity::getFileType)
                .orderByDesc(MediaFileEntity::getCreateTime);

        // 查询实体列表并转换为VO列表
        List<MediaFileEntity> entityList = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(entityList)) {
            return Lists.newArrayList();
        }

        // 获取所有父ID，批量查询父文件夹名称
        Set<Long> parentIds = entityList.stream()
                .map(MediaFileEntity::getParentId)
                .collect(Collectors.toSet());
        Map<Long, String> parentNameMap;
        if (!parentIds.isEmpty()) {
            List<MediaFileEntity> parentEntities = this.listByIds(parentIds);
            parentNameMap = parentEntities.stream()
                    .collect(Collectors.toMap(
                            MediaFileEntity::getId,
                            MediaFileEntity::getFilename,
                            (k1, k2) -> k1
                    ));
        } else {
            parentNameMap = new HashMap<>();
        }

        return entityList.stream().map(fileEntity -> {
            MediaFileVO vo = new MediaFileVO();
            BeanUtils.copyProperties(fileEntity, vo); // 复制共同字段
            vo.setParentFilename(parentNameMap.getOrDefault(fileEntity.getParentId(), ""));

            // 生成预览地址和缩略图地址（仅图片和视频需要）
            if (fileEntity.getFileType() == FileType.PHOTO.getCode() || fileEntity.getFileType() == FileType.VIDEO.getCode()) {
                // 预览地址：使用注入的配置地址
                vo.setPreviewUrl(mediaServerUrl + "/file/preview?id=" + fileEntity.getId());
                vo.setDownloadUrl(mediaServerUrl + "/file/download?id=" + fileEntity.getId());
                // 缩略图地址：使用注入的配置地址
                if (fileEntity.getThumbnailPath() != null) {
                    vo.setThumbnailUrl(mediaServerUrl + "/file/thumbnail?id=" + fileEntity.getId());
                }
            }

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<FolderTreeNodeVO> getFolderTree() {
        // 查询所有有效文件夹（未删除且是文件夹）
        LambdaQueryWrapper<MediaFileEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MediaFileEntity::getFolderFlag, FileConstant.FolderFlagEnum.YES.getCode())
                .eq(MediaFileEntity::getDelFlag, FileConstant.DelFlagEnum.NO.getCode())
                .orderByAsc(MediaFileEntity::getCreateTime);

        List<MediaFileEntity> folderList = this.list(queryWrapper);

        if (CollectionUtils.isEmpty(folderList)) {
            return Lists.newArrayList();
        }

        // 转换为FolderTreeVO列表
        List<FolderTreeNodeVO> treeVOList = folderList.stream()
                .map(folder -> new FolderTreeNodeVO(
                        folder.getId(),
                        folder.getFilename(),
                        folder.getParentId()
                )).collect(Collectors.toList());

        // 构建树形结构
        return buildFolderTree(treeVOList, 0L);
    }

    @Override
    public String renameFile(RenameFileForm renameForm, Long userId) {
        // 验证文件/文件夹是否存在
        MediaFileEntity fileEntity = this.getById(renameForm.getId());
        if (fileEntity == null || fileEntity.getDelFlag() == FileConstant.DelFlagEnum.YES.getCode()) {
            return "文件/文件夹不存在";
        }

        // 检查新名称是否与当前名称相同
        if (Objects.equals(fileEntity.getFilename(), renameForm.getNewFilename())) {
            return "请使用一个新名称";
        }

        // 检查新名称是否已被占用
        LambdaQueryWrapper<MediaFileEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MediaFileEntity::getParentId, fileEntity.getParentId())
                .eq(MediaFileEntity::getFilename, renameForm.getNewFilename())
                .eq(MediaFileEntity::getFolderFlag, FileConstant.DelFlagEnum.NO.getCode());
        if (this.count(queryWrapper) > 0) {
            return "该名称已被占用";
        }

        // 更新名称
        fileEntity.setFilename(renameForm.getNewFilename());
        fileEntity.setUpdateBy(userId);
        fileEntity.setUpdateTime(LocalDateTime.now());

        return this.updateById(fileEntity) ? "" : "重命名失败";
    }

    @Override
    public String batchMoveFiles(MoveFilesForm moveForm, Long userId) {
        List<Long> moveFilesIds = moveForm.getIds();
        Long targetParentId = moveForm.getTargetParentId();

        // 验证目标文件夹是否存在
        String checkResult = checkParentFolder(targetParentId);
        if (checkResult != null) {
            return checkResult;
        }

        // 验证要移动的文件/文件夹是否存在且未被删除
        LambdaQueryWrapper<MediaFileEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MediaFileEntity::getDelFlag, FileConstant.DelFlagEnum.NO.getCode())
                .in(MediaFileEntity::getId, moveFilesIds);
        List<MediaFileEntity> fileEntities = this.list(queryWrapper);
        if (fileEntities.size() != moveFilesIds.size()) {
            return "部分文件/文件夹不存在或已被删除";
        }

        // 检查是否存在循环移动（不能移动到自身或子文件夹下）
        for (Long fileId : moveFilesIds) {
            if (Objects.equals(fileId, targetParentId)) {
                return "不能将文件夹移动到自身下";
            }

            // 检查是否移动到子文件夹下
            if (checkIsChildFolder(fileId, targetParentId)) {
                return "不能将文件夹移动到其子文件夹下";
            }
        }

        // 批量更新父ID
        List<MediaFileEntity> updateList = fileEntities.stream().map(entity -> {
            entity.setParentId(targetParentId);
            entity.setUpdateBy(userId);
            entity.setUpdateTime(LocalDateTime.now());
            return entity;
        }).collect(Collectors.toList());

        return this.updateBatchById(updateList) ? "" : "移动失败";
    }

    @Override
    public String batchDeleteFiles(DeleteFilesForm deleteForm, Long userId) {
        // 验证待删除的文件/文件夹是否存在且未被删除
        LambdaQueryWrapper<MediaFileEntity> existQuery = new LambdaQueryWrapper<>();
        existQuery.eq(MediaFileEntity::getDelFlag, FileConstant.DelFlagEnum.NO.getCode())
                .in(MediaFileEntity::getId, deleteForm.getIds());

        List<MediaFileEntity> fileEntities  = this.list(existQuery);
        if (CollectionUtils.isEmpty(fileEntities )) {
            return "所有文件/文件夹均不存在或已被删除";
        }

        if (fileEntities .size() != deleteForm.getIds().size()) {
            return "部分文件/文件夹不存在或已被删除";
        }

        // 获取所有需要删除的ID（包括子文件/文件夹）
        Set<Long> allDeleteIds = new HashSet<>();
        for (MediaFileEntity entity : fileEntities) {
            // 如果是文件夹，递归获取所有子文件/文件夹ID
            if (FileConstant.FolderFlagEnum.YES.getCode().equals(entity.getFolderFlag())) {
                List<Long> childIds = getAllChildIds(entity.getId());
                allDeleteIds.addAll(childIds);
            }
            allDeleteIds.add(entity.getId());
        }

        // 批量更新删除标识
        MediaFileEntity updateEntity = new MediaFileEntity();
        updateEntity.setDelFlag(FileConstant.DelFlagEnum.YES.getCode());
        updateEntity.setUpdateBy(userId);
        updateEntity.setUpdateTime(LocalDateTime.now());

        LambdaQueryWrapper<MediaFileEntity> updateWrapper = new LambdaQueryWrapper<>();
        updateWrapper.in(MediaFileEntity::getId, allDeleteIds);

        boolean success = this.update(updateEntity, updateWrapper);
        return success ? "" : "删除失败";
    }

    @Override
    public void previewFile(Long id, HttpServletResponse response) {
        // 查询文件信息
        MediaFileEntity fileEntity = this.getById(id);
        if (fileEntity == null || fileEntity.getDelFlag() == FileConstant.DelFlagEnum.YES.getCode()) {
            throw new BusinessException("文件不存在或已被删除");
        }

        // 验证是否为图片或视频类型
        Integer fileType = fileEntity.getFileType();
        if (!(fileType.equals(FileType.PHOTO.getCode()) || fileType.equals(FileType.VIDEO.getCode()))) {
            throw new BusinessException("不支持的预览文件类型");
        }

        // 从MinIO获取文件流
        try (InputStream inputStream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .object(fileEntity.getStoragePath())
                        .build());
             OutputStream out = response.getOutputStream()) {

            // 设置响应头
            String fileName = URLEncoder.encode(fileEntity.getFilename(), StandardCharsets.UTF_8.name());
            String suffix = FileUtil.getFileSuffix(fileEntity.getFilename());

            // 根据文件类型设置Content-Type
            String contentType;
            if (fileType.equals(FileType.PHOTO.getCode())) {
                contentType = "image/" + FileUtil.getFileExtName(suffix);
            } else {
                contentType = "video/" + FileUtil.getFileExtName(suffix);
            }

            response.setContentType(contentType);
            // 使用inline模式让浏览器直接渲染内容，而非下载
            response.setHeader("Content-Disposition", "inline;filename=" + fileName);
            // 设置缓存控制.浏览器可以缓存该文件内容1小时（3600秒），在此期间再次请求相同资源时，将直接使用缓存，无需重新下载
            response.setHeader("Cache-Control", "max-age=3600");

            // 写入响应流
            byte[] buffer = new byte[1024 * 4];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.flush();

        } catch (Exception e) {
            log.error("文件预览失败", e);
            throw new BusinessException("文件预览失败：" + e.getMessage());
        }
    }

    @Override
    public void downloadFile(Long id, HttpServletResponse response) {
        // 查询文件信息
        MediaFileEntity fileEntity = this.getById(id);
        if (fileEntity == null || fileEntity.getDelFlag() == FileConstant.DelFlagEnum.YES.getCode()) {
            log.error("文件不存在或已被删除");
            throw new ServiceException("文件不存在或已被删除");
        }

        // 验证是否为文件（不是文件夹）
        if (fileEntity.getFolderFlag() == FileConstant.FolderFlagEnum.YES.getCode()) {
            throw new ServiceException("不能下载文件夹");
        }

        // 从存储系统获取文件
        try(InputStream inputStream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .object(fileEntity.getStoragePath())
                        .build());
            OutputStream outputStream = response.getOutputStream()) {
            String encodedFilename = URLEncoder.encode(fileEntity.getFilename(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment;filename=" + encodedFilename);
            response.setHeader("Cache-Control", "no-cache");

            // 写入输出流
            byte[] buffer = new byte[1024 * 4];
            int len;
            while ((len = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, len);
            }
            outputStream.flush();

        } catch (Exception e) {
            log.error("文件下载失败", e);
            throw new ServiceException("文件下载失败：" + e.getMessage());
        }
    }

    @Override
    public FileResource getFileResource(Long fileId) {
        // 查询文件信息
        MediaFileEntity fileEntity = this.getById(fileId);
        if (fileEntity == null || fileEntity.getDelFlag() == FileConstant.DelFlagEnum.YES.getCode()) {
            throw new BusinessException("文件不存在或已删除");
        }
        if (fileEntity.getFolderFlag() == FileConstant.FolderFlagEnum.YES.getCode()) {
            throw new BusinessException("不能预览文件夹");
        }

        try {
            // 从MinIO获取文件流
            InputStream stream = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(fileEntity.getStoragePath())
                            .build());

            // 封装返回结果
            FileResource fileResource = new FileResource();
            fileResource.setFileName(fileEntity.getFilename());
            fileResource.setResource(new InputStreamResource(stream));
            return fileResource;
        } catch (Exception e) {
            log.error("预览文件失败", e);
            throw new BusinessException("预览文件失败：" + e.getMessage());
        }
    }

    @Override
    public MediaFileDetailVO getFileDetail(Long id) {
        // 查询文件信息
        MediaFileEntity fileEntity = this.getById(id);
        if (fileEntity == null || fileEntity.getDelFlag() == FileConstant.DelFlagEnum.YES.getCode()) {
            return null;
        }

        // 查询父文件夹名称
        String parentFilename = "";
        if (fileEntity.getParentId() != 0) {
            MediaFileEntity parentEntity = this.getById(fileEntity.getParentId());
            if (parentEntity != null) {
                parentFilename = parentEntity.getFilename();
            }
        }

        // 转换为详情VO
        MediaFileDetailVO detailVO = new MediaFileDetailVO();
        BeanUtils.copyProperties(fileEntity, detailVO);
        detailVO.setParentFilename(parentFilename);



        // 生成预览地址和缩略图地址（仅图片和视频需要）
        if (fileEntity.getFileType() == FileType.PHOTO.getCode() || fileEntity.getFileType() == FileType.VIDEO.getCode()) {
            // 预览地址：使用注入的配置地址
            detailVO.setPreviewUrl(mediaServerUrl + "media/file/preview?id=" + fileEntity.getId());
            // 缩略图地址：使用注入的配置地址
            if (fileEntity.getThumbnailPath() != null) {
                detailVO.setThumbnailUrl(mediaServerUrl + "media/file/thumbnail?id=" + fileEntity.getId());
            }
        }

        return detailVO;
    }

    @Override
    public SpaceUsageVO getSpaceUsage() {
        SpaceUsageVO result = new SpaceUsageVO();
        // 初始化统计对象
        FileTypeStatsVO photoStats = new FileTypeStatsVO();
        FileTypeStatsVO videoStats = new FileTypeStatsVO();
        FileTypeStatsVO compressedStats = new FileTypeStatsVO();
        FileTypeStatsVO otherStats = new FileTypeStatsVO(); // 其他类型（暂不返回）

        try {
            // 列出MinIO存储桶中的所有对象（分页处理避免内存溢出）
            ListObjectsArgs listArgs = ListObjectsArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .recursive(true) // 递归查询所有子目录
                    .build();

            Iterable<Result<Item>> results = minioClient.listObjects(listArgs);

            // 遍历所有对象，统计类型、数量和大小
            for (Result<Item> resultItem : results) {
                Item item = resultItem.get();
                if (item.isDir()) {
                    continue; // 跳过文件夹
                }

                String fileName = item.objectName(); // 获取文件名（含路径）
                long fileSizeBytes = item.size(); // 文件大小（字节）

                // 2.1 根据文件名判断文件类型
                FileType fileType = FileUtil.getFileType(fileName);
                // 2.2 累加统计数据（数量+1，大小累加字节）
                switch (fileType) {
                    case PHOTO:
                        photoStats.setCount(photoStats.getCount() + 1);
                        photoStats.setSize(photoStats.getSize() + fileSizeBytes);
                        break;
                    case VIDEO:
                        videoStats.setCount(videoStats.getCount() + 1);
                        videoStats.setSize(videoStats.getSize() + fileSizeBytes);
                        break;
                    case COMPRESS:
                        compressedStats.setCount(compressedStats.getCount() + 1);
                        compressedStats.setSize(compressedStats.getSize() + fileSizeBytes);
                        break;
                    default:
                        otherStats.setCount(otherStats.getCount() + 1);
                        otherStats.setSize(otherStats.getSize() + fileSizeBytes);
                }
            }

            // 转换单位（字节 → 兆MB，1MB=1024*1024字节）
            convertBytesToMb(photoStats);
            convertBytesToMb(videoStats);
            convertBytesToMb(compressedStats);

            // 设置统计结果
            result.setPhoto(photoStats);
            result.setVideo(videoStats);
            result.setCompressed(compressedStats);

            // 计算总已用空间和剩余空间
            long totalUsedBytes = photoStats.getSize() * 1024L * 1024L
                    + videoStats.getSize() * 1024L * 1024L
                    + compressedStats.getSize() * 1024L * 1024L
                    + otherStats.getSize(); // 包含其他类型文件
            result.setUsedSpace(totalUsedBytes / (1024L * 1024L));

            Integer bucketHardQuota = minioConfig.getBucketHardQuota();
            result.setRemainingSpace(Math.max(0, bucketHardQuota * 1024L - result.getUsedSpace()));

        } catch (Exception e) {
            log.error("从MinIO获取空间使用情况失败", e);
            throw new BusinessException("获取空间使用情况失败：" + e.getMessage());
        }

        return result;
    }

    @Override
    public String uploadTaskFile(UploadTaskFileForm uploadTaskFileForm) {

        // 自动创建任务专用父文件夹(如不存在)
        Long taskFolderId = getOrCreateFlightFolder(uploadTaskFileForm.getTaskId());

        // 验证文件
        MultipartFile file = uploadTaskFileForm.getFile();
        if (file.isEmpty()) {
            return "上传文件内容为空";
        }

        // 处理文件类型映射
        FileType fileType = mapFlightFileType(uploadTaskFileForm.getType());

        // 构建媒体文件实体
        MediaFileEntity mediaFile = new MediaFileEntity();
        mediaFile.setParentId(taskFolderId);
        mediaFile.setFilename(file.getOriginalFilename());
        mediaFile.setFileSize(file.getSize());
        mediaFile.setFolderFlag(FileConstant.FolderFlagEnum.NO.getCode());
        mediaFile.setFileType(fileType.getCode());
        mediaFile.setDelFlag(FileConstant.DelFlagEnum.NO.getCode());
        mediaFile.setCreateBy(0L);
        mediaFile.setCreateTime(LocalDateTime.now());
        mediaFile.setUpdateBy(0L);
        mediaFile.setUpdateTime(LocalDateTime.now());
        mediaFile.setShootTime(uploadTaskFileForm.getShootTime());

        mediaFile.setLatitude(uploadTaskFileForm.getLatitude());
        mediaFile.setLongitude(uploadTaskFileForm.getLongitude());
        mediaFile.setHeight(uploadTaskFileForm.getHeight());
        mediaFile.setPitch(uploadTaskFileForm.getPitch());
        mediaFile.setDirection(uploadTaskFileForm.getDirection());

        // 处理文件名重复
        handleDuplicateFileName(mediaFile);

        // 保存文件到存储系统
        try {
            String storagePath = saveFileToStorage(file, mediaFile.getFilename(), fileType);
            mediaFile.setStoragePath(storagePath);

            // 保存图片缩略图
            if (fileType == FileType.PHOTO) {
                String thumbnailPath = saveThumbnailToStorage(file, mediaFile.getFilename());
                mediaFile.setThumbnailPath(thumbnailPath);
            }

        } catch (Exception e) {
            log.error("无人机文件存储失败", e);
            return "文件存储失败：" + e.getMessage();
        }

        // 保存到数据库
        return this.save(mediaFile) ? "" : "文件保存到数据库失败";
    }

    @Override
    public void getThumbnail(Long id, HttpServletResponse response) {
        // 查询文件信息
        MediaFileEntity fileEntity = this.getById(id);
        if (fileEntity == null || fileEntity.getDelFlag() == FileConstant.DelFlagEnum.YES.getCode()) {
            throw new BusinessException("文件不存在或已被删除");
        }

        // 检查是否有缩略图
        if (StringUtils.isBlank(fileEntity.getThumbnailPath())) {
            throw new BusinessException("该文件没有缩略图");
        }

        // 从MinIO获取缩略图
        try (InputStream inputStream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .object(fileEntity.getThumbnailPath())
                        .build());
             OutputStream outputStream = response.getOutputStream()
        ) {

            // 设置响应头
            response.setContentType("image/jpeg");
            response.setHeader("Content-Disposition", "inline;filename=" +
                    URLEncoder.encode(fileEntity.getFilename(), StandardCharsets.UTF_8.name()));

            // 写入响应流
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }
            outputStream.flush();
        } catch (Exception e) {
            log.error("获取缩略图失败", e);
            throw new BusinessException("获取缩略图失败：" + e.getMessage());
        }
    }

    /**
     * 映射无人机文件类型到媒体模块类型
     * @param flightType
     * @return
     */
    private FileType mapFlightFileType(Integer flightType) {
        switch (flightType) {
            case 1: return FileType.PHOTO;    // 图片
            case 3: return FileType.VIDEO;    // MP4视频
            case 4: return FileType.OTHER;     // tif格式
            default: throw new BusinessException("不支持的文件类型");
        }
    }

    /**
     * 根据任务信息获取或创建多级任务文件夹
     */
    private Long getOrCreateFlightFolder(Long taskId) {
        // 查询任务执行计划信息
        TaskExecutionPlanDTO taskPlan = taskExecutionPlanMapper.selectTaskExecutionPlanById(taskId);
        if (taskPlan == null) {
            throw new BusinessException("任务信息不存在");
        }

        // 定义文件夹层级结构
        List<String> folderLevels = buildFolderLevels(taskPlan);

        // 逐级创建文件夹（从根目录开始）
        Long parentId = 0L; // 根目录父ID为0
        for (String folderName : folderLevels) {
            // 检查当前层级文件夹是否已存在
            MediaFileEntity existingFolder = getFolderByParentAndName(parentId, folderName);
            if (existingFolder != null) {
                parentId = existingFolder.getId(); // 存在则使用现有文件夹ID
            } else {
                // 不存在则创建新文件夹
                MediaFileEntity mediaFileEntity = new MediaFileEntity();
                mediaFileEntity.setParentId(parentId);
                mediaFileEntity.setFilename(folderName);
                mediaFileEntity.setFileType(FileType.FOLDER.getCode());
                mediaFileEntity.setFolderFlag(FileConstant.FolderFlagEnum.YES.getCode()); // 1表示是文件夹
                mediaFileEntity.setDelFlag(FileConstant.DelFlagEnum.NO.getCode()); // 0表示未删除
                mediaFileEntity.setCreateBy(0L);
                mediaFileEntity.setCreateTime(LocalDateTime.now());
                mediaFileEntity.setUpdateBy(0L);
                mediaFileEntity.setUpdateTime(LocalDateTime.now());
                handleDuplicateFileName(mediaFileEntity);
                this.save(mediaFileEntity);
                parentId = mediaFileEntity.getId();
            }
        }

        return parentId;
    }

    /**
     * 构建文件夹层级
     */
    private List<String> buildFolderLevels(TaskExecutionPlanDTO taskPlan) {
        List<String> levels = new ArrayList<>();

        // 一级目录
        levels.add("任务成果");

        // 二级目录：任务模块
        String moduleName = getModuleNameByCode(taskPlan.getTaskModule());
        levels.add(moduleName);

        // 三级目录：任务执行日期（如果有计划时间）
        String execDate = taskPlan.getPlanExecTime().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        levels.add(execDate);

        // 四级目录：任务ID+任务名称（截断过长名称）
        String taskName = taskPlan.getFlightServiceTaskName();
        if (taskName.length() > 255) {
            taskName = taskName.substring(0, 255) + "...";
        }
        levels.add(String.format("任务_%s_%d", taskName, taskPlan.getId()));

        return levels;
    }

    /**
     * 根据模块编码获取模块名称
     */
    private String getModuleNameByCode(Integer moduleCode) {
        /*Map<Integer, String> moduleMap = new HashMap<>();
        moduleMap.put(1, "巡检任务");
        moduleMap.put(2, "测绘任务");
        moduleMap.put(3, "救援任务");
        return moduleMap.getOrDefault(moduleCode, "其他任务");*/
        return "巡检任务";
    }

    /**
     * 根据父ID和文件夹名称查询文件夹
     */
    private MediaFileEntity getFolderByParentAndName(Long parentId, String folderName) {
        LambdaQueryWrapper<MediaFileEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MediaFileEntity::getParentId, parentId)
                .eq(MediaFileEntity::getFilename, folderName)
                .eq(MediaFileEntity::getFolderFlag, FileConstant.FolderFlagEnum.YES.getCode())
                .eq(MediaFileEntity::getDelFlag, FileConstant.DelFlagEnum.NO.getCode());
        return this.getOne(queryWrapper);
    }

    /**
     * 将字节转换为兆（MB）
     */
    private void convertBytesToMb(FileTypeStatsVO stats) {
        if (stats.getSize() == null) {
            stats.setSize(0L);
            return;
        }
        // 字节 → MB（保留整数，不足1MB按0计算）
        stats.setSize(stats.getSize() / (1024L * 1024L));
    }

    /**
     * 递归获取所有子文件/文件夹ID
     * @param parentId 父文件夹ID
     * @return 所有子文件/文件夹ID列表
     */
    private List<Long> getAllChildIds(Long parentId) {
        LambdaQueryWrapper<MediaFileEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MediaFileEntity::getParentId, parentId)
                .eq(MediaFileEntity::getDelFlag, FileConstant.DelFlagEnum.NO.getCode());
        List<MediaFileEntity> childEntities = this.list(queryWrapper);

        List<Long> childIds = new ArrayList<>();
        for (MediaFileEntity entity : childEntities) {
            childIds.add(entity.getId());
            // 如果是文件夹，递归获取其子文件/文件夹
            if (FileConstant.FolderFlagEnum.YES.getCode().equals(entity.getFolderFlag())) {
                childIds.addAll(getAllChildIds(entity.getId()));
            }
        }
        return childIds;
    }

    /**
     * 检查目标文件夹是否是源文件夹的子文件夹
     * @param sourceId 源文件夹ID
     * @param targetId 目标文件夹ID
     * @return 是否是子文件夹
     */
    private boolean checkIsChildFolder(Long sourceId, Long targetId) {
        // 查询目标文件夹的所有父级
        List<Long> parentIds = new ArrayList<>();
        Long currentId = targetId;

        while (currentId != 0) {
            MediaFileEntity entity = this.getById(currentId);
            if (entity == null) {
                break;
            }
            parentIds.add(entity.getId());
            currentId = entity.getParentId();
        }

        return parentIds.contains(sourceId);
    }

    /**
     * 递归构建文件夹树形结构
     * @param allFolders 所有文件夹列表
     * @param parentId 父级ID
     * @return 树形结构列表
     */
    private List<FolderTreeNodeVO> buildFolderTree(List<FolderTreeNodeVO> allFolders, Long parentId) {
        return allFolders.stream()
                .filter(folder -> parentId.equals(folder.getParentId()))
                .map(folder -> {
                    // 递归查找子文件夹
                    folder.setChildren(buildFolderTree(allFolders, folder.getId()));
                    return folder;
                })
                .collect(Collectors.toList());
    }

    private void getImageExif(FileType fileType, MultipartFile file, MediaFileEntity mediaFileEntity) {
        if (fileType == FileType.PHOTO || fileType == FileType.VIDEO) {
            try {
                ImageExifDTO imageExifDTO = FileUtil.parseExif(file);
                mediaFileEntity.setShootDevice(imageExifDTO.getDevice());
                mediaFileEntity.setShootTime(imageExifDTO.getShootTime());
                mediaFileEntity.setLatitude(imageExifDTO.getLatitude());
                mediaFileEntity.setLongitude(imageExifDTO.getLongitude());
            } catch (IOException e) {
                log.error("解析EXIF信息失败", e);
            } catch (ImageProcessingException e) {
                log.error("解析EXIF信息失败", e);
            }
        }
    }

    private @Nullable String checkParentFolder(Long uploadForm) {
        if (!uploadForm.equals(0L)) {
            MediaFileEntity parentFolder = this.getById(uploadForm);
            if (Objects.isNull(parentFolder) || parentFolder.getFolderFlag() != 1 || parentFolder.getDelFlag() == 1) {
                return "父文件夹不存在或不是有效文件夹";
            }
        }
        return null;
    }

    /**
     * 保存文件到MinIO存储
     * @param file 上传的文件
     * @param filename 处理后的文件名
     * @return 存储路径（MinIO中的对象名）
     */
    private String saveFileToStorage(MultipartFile file, String filename, FileType fileType) throws Exception {
        try {
            // 检查存储桶是否存在，不存在则创建
            boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .build());
            if (!bucketExists) {
                throw new BusinessException("文件存储系统未初始化完成，请联系管理员。");
            }

            // 生成存储路径（按日期+UUID组织，避免重名）
            String dateDir = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
            String objectName = fileType.getStoragePath() + FileConstant.SLASH + dateDir + FileConstant.SLASH /*+ UUID.randomUUID() + "_"*/ + filename;

            // 上传文件到MinIO
            try (InputStream inputStream = file.getInputStream()) {
                minioClient.putObject(PutObjectArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .object(objectName)
                        .stream(inputStream, file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build());
            }

            // 返回MinIO中的对象路径（用于后续下载/访问）
            return objectName;
        } catch (MinioException e) {
            log.error("MinIO文件上传失败: {}", e);
            throw new Exception("文件存储失败: " + e.getMessage());
        }
    }

    /**
     * 保存缩略图到MinIO存储
     * @param file 上传的文件
     * @param filename 处理后的文件名
     * @return 存储路径（MinIO中的对象名）
     */
    private String saveThumbnailToStorage(MultipartFile file, String filename) throws Exception {
        try {
            // 生成并保存缩略图
            InputStream thumbnailStream = FileUtil.generateImageThumbnail(file.getInputStream());

            // 生成存储路径（按日期+UUID组织，避免重名）
            String dateDir = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
            String thumbnailPath = "Thumbnails" + FileConstant.SLASH + dateDir + FileConstant.SLASH + UUID.randomUUID() + "_" + filename;

            // 上传文件到MinIO
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(thumbnailPath)
                            .stream(thumbnailStream, thumbnailStream.available(), -1)
                            .contentType(file.getContentType())
                            .build());

            // 返回MinIO中的对象路径（用于后续下载/访问）
            return thumbnailPath;
        } catch (MinioException e) {
            log.error("MinIO文件上传失败: {}", e);
            throw new Exception("文件存储失败: " + e.getMessage());
        }
    }


    /**
     * 处理文件名重复问题，当存在同名文件时，自动为当前文件名添加编号（如：filename(1).txt）
     *
     * @param mediaFileEntity 需要处理的媒体文件实体对象，包含文件名、父级ID等信息
     */
    private void handleDuplicateFileName(MediaFileEntity mediaFileEntity) {
        String originalFileName = mediaFileEntity.getFilename();
        String fileNameWithoutSuffix;
        String fileSuffix;

        // 分离文件名和后缀
        int lastDotPosition = originalFileName.lastIndexOf(FileConstant.POINT_STR);
        if (lastDotPosition == -1) {
            fileNameWithoutSuffix = originalFileName;
            fileSuffix = "";
        } else {
            fileNameWithoutSuffix = originalFileName.substring(0, lastDotPosition);
            fileSuffix = FileUtil.getFileSuffix(originalFileName);
        }

        // 查询同一目录下未被删除的文件列表
        LambdaQueryWrapper<MediaFileEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MediaFileEntity::getParentId, mediaFileEntity.getParentId())
                .eq(MediaFileEntity::getDelFlag, FileConstant.DelFlagEnum.NO.getCode());
        List<MediaFileEntity> existingFiles = this.list(queryWrapper);

        // 检查是否存在完全同名的文件
        boolean hasDuplicate = existingFiles.stream().
                anyMatch(file -> mediaFileEntity.getFilename().equals(file.getFilename()));
        // 无重名，直接返回
        if (!hasDuplicate) {
            return;
        }

        // 构造正则表达式匹配已编号的文件名（如：filename(1).txt）
        String pattern = Pattern.quote(fileNameWithoutSuffix + FileConstant.CN_LEFT_PARENTHESES_STR)
                + "[1-9][0-9]*"
                + Pattern.quote(FileConstant.CN_RIGHT_PARENTHESES_STR + fileSuffix);
        Pattern regexPattern = Pattern.compile(pattern);

        // 提取所有符合格式的序号
        Set<Integer> existingNumbers = new HashSet<>();
        for (MediaFileEntity file : existingFiles) {
            Matcher matcher = regexPattern.matcher(file.getFilename());
            if (matcher.matches()) {
                try {
                    String filename = file.getFilename();
                    int pointPositionLeft = filename.lastIndexOf(FileConstant.CN_LEFT_PARENTHESES_STR);
                    int pointPositionRight = filename.lastIndexOf(FileConstant.CN_RIGHT_PARENTHESES_STR);
                    Integer number = Integer.parseInt(filename.substring(pointPositionLeft + 1, pointPositionRight));
                    existingNumbers.add(number);
                } catch (NumberFormatException e) {
                    // 忽略非数字的异常情况
                }
            }
        }

        // 计算新序号：从2开始找最小的未使用序号
        int newNumber = 2;
        while (existingNumbers.contains(newNumber)) {
            newNumber++;
        }

        // 生成新文件名
        String newFileName = new StringBuilder()
                .append(fileNameWithoutSuffix)
                .append(FileConstant.CN_LEFT_PARENTHESES_STR)
                .append(newNumber)
                .append(FileConstant.CN_RIGHT_PARENTHESES_STR)
                .append(fileSuffix)
                .toString();

        mediaFileEntity.setFilename(newFileName);
    }

    /**
     * 递归查询指定文件夹下的所有子文件夹ID（仅包括未删除的有效文件夹）
     * @param parentId 父文件夹ID
     * @param folderIds 收集子文件夹ID的列表
     */
    private void findAllSubFolders(Long parentId, List<Long> folderIds) {
        LambdaQueryWrapper<MediaFileEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MediaFileEntity::getParentId, parentId)
                .eq(MediaFileEntity::getFolderFlag, FileConstant.FolderFlagEnum.YES.getCode()) // 只查文件夹
                .eq(MediaFileEntity::getDelFlag, FileConstant.DelFlagEnum.NO.getCode()); // 只查未删除的
        List<MediaFileEntity> subFolders = this.list(wrapper);

        for (MediaFileEntity subFolder : subFolders) {
            Long subFolderId = subFolder.getId();
            folderIds.add(subFolderId);
            // 递归查询子文件夹的子文件夹
            findAllSubFolders(subFolderId, folderIds);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String uploadRealtimeTaskFile(UploadRealtimeTaskFileForm form) {
        try {
            // 1. 根据无人机SN码（dss_drone表中的SN号）、实际开始时间查询任务执行计划
            // 如果提供了实际结束时间，则同时匹配时间范围；否则只匹配实际开始时间（用于任务中途实时上传）
            TaskExecutionPlanDTO task = taskExecutionPlanMapper.selectTaskByBoxSnAndTimeRange(
                    form.getBoxSn(),
                    form.getStartTime(),
                    form.getEndTime()
            );

            if (task == null) {
                if (form.getEndTime() != null) {
                    log.warn("未找到匹配的任务执行计划，无人机SN: {}, 实际开始时间: {}, 实际结束时间: {}",
                            form.getBoxSn(), form.getStartTime(), form.getEndTime());
                } else {
                    log.warn("未找到匹配的任务执行计划，无人机SN: {}, 实际开始时间: {}",
                            form.getBoxSn(), form.getStartTime());
                }
                return "未找到匹配的任务执行计划";
            }

            // 2. 自动创建任务专用父文件夹(如不存在)
            Long taskFolderId = getOrCreateFlightFolder(task.getId().longValue());

            // 3. 验证文件
            MultipartFile file = form.getFile();
            if (file == null || file.isEmpty()) {
                return "上传文件内容为空";
            }

            // 4. 处理文件类型映射
            FileType fileType = mapFlightFileType(form.getMediaType());

            // 5. 构建媒体文件实体
            MediaFileEntity mediaFile = new MediaFileEntity();
            mediaFile.setParentId(taskFolderId);
            mediaFile.setFilename(file.getOriginalFilename());
            // 使用表单中的fileSize，如果没有则使用file.getSize()
            mediaFile.setFileSize(form.getFileSize() != null ? form.getFileSize() : file.getSize());
            mediaFile.setFolderFlag(FileConstant.FolderFlagEnum.NO.getCode());
            mediaFile.setFileType(fileType.getCode());
            mediaFile.setDelFlag(FileConstant.DelFlagEnum.NO.getCode());
            mediaFile.setCreateBy(0L);
            mediaFile.setCreateTime(LocalDateTime.now());
            mediaFile.setUpdateBy(0L);
            mediaFile.setUpdateTime(LocalDateTime.now());
            // 使用timeStamp作为拍摄时间，如果没有则使用当前时间
            mediaFile.setShootTime(form.getTimeStamp() != null ? form.getTimeStamp() : LocalDateTime.now());
            
            // 设置地理信息
            mediaFile.setLongitude(form.getLng());
            mediaFile.setLatitude(form.getLat());
            if (form.getHeight() != null) {
                mediaFile.setHeight(form.getHeight().doubleValue());
            }
            
            // 设置拍摄设备为无人机SN
            mediaFile.setShootDevice(form.getBoxSn());
            
            // 关联任务ID
            mediaFile.setTaskId(task.getId().longValue());
            
            // 设置视频开始时间和结束时间（仅视频时有效）
            if (form.getVideoStart() != null) {
                mediaFile.setVideoStart(form.getVideoStart());
            }
            if (form.getVideoEnd() != null) {
                mediaFile.setVideoEnd(form.getVideoEnd());
            }

            // 6. 处理文件名重复
            handleDuplicateFileName(mediaFile);

            // 7. 如果有imgUrl，直接使用；否则保存文件到存储系统
            if (StringUtils.isNotBlank(form.getImgUrl())) {
                // 使用提供的URL
                mediaFile.setStoragePath(form.getImgUrl());
            } else {
                // 保存文件到存储系统
                try {
                    String storagePath = saveFileToStorage(file, mediaFile.getFilename(), fileType);
                    mediaFile.setStoragePath(storagePath);

                    // 保存图片缩略图
                    if (fileType == FileType.PHOTO) {
                        String thumbnailPath = saveThumbnailToStorage(file, mediaFile.getFilename());
                        mediaFile.setThumbnailPath(thumbnailPath);
                    }
                } catch (Exception e) {
                    log.error("文件存储失败", e);
                    return "文件存储失败：" + e.getMessage();
                }
            }

            // 8. 保存到数据库
            boolean saveSuccess = this.save(mediaFile);
            if (!saveSuccess) {
                return "文件保存到数据库失败";
            }

            // 9. 如果任务状态为"执行中"（状态码2）且实际结束时间已过，更新任务状态为"已完成"（状态码4）
            if (task.getStatus() != null && task.getStatus() == 2) { // 2 = 执行中
                if (task.getActualEndTime() != null && task.getActualEndTime().isBefore(LocalDateTime.now())) {
                    // 调用flightservice更新任务状态
                    updateTaskStatus(task.getId(), 4); // 4 = 已完成
                    log.info("任务执行计划状态已更新为已完成，任务ID: {}", task.getId());
                }
            }

            log.info("实时任务文件上传并关联任务成功，任务ID: {}, 文件: {}", task.getId(), file.getOriginalFilename());
            return ""; // 成功返回空字符串
        } catch (Exception e) {
            log.error("上传实时任务文件并关联任务失败", e);
            return "上传实时任务文件并关联任务失败: " + e.getMessage();
        }
    }

    /**
     * 调用flightservice更新任务状态
     * @param taskId 任务ID
     * @param status 任务状态
     */
    private void updateTaskStatus(Integer taskId, Integer status) {
        try {
            String updateUrl = flightServiceUrl + "/taskExecutionPlan/updateStatus";
            
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("id", taskId);
            requestBody.put("status", status);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
            
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<com.skydss.common.core.web.domain.AjaxResult> response = restTemplate.exchange(
                    updateUrl,
                    HttpMethod.PUT,
                    requestEntity,
                    com.skydss.common.core.web.domain.AjaxResult.class
            );
            
            com.skydss.common.core.web.domain.AjaxResult result = response.getBody();
            if (result == null || !result.isSuccess()) {
                String errorMsg = result != null ? (String) result.get(com.skydss.common.core.web.domain.AjaxResult.MSG_TAG) : "更新失败";
                log.error("更新任务状态失败，任务ID: {}, 错误信息: {}", taskId, errorMsg);
            }
        } catch (Exception e) {
            log.error("调用flightservice更新任务状态失败，任务ID: {}", taskId, e);
        }
    }

}