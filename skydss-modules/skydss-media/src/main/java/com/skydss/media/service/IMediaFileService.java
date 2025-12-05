package com.skydss.media.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.media.domain.entity.MediaFileEntity;
import com.skydss.media.domain.form.*;
import com.skydss.media.domain.vo.*;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * 媒体文件/文件夹表Service
 * @author yuejh
 * @since 2025-08-27
 */
public interface IMediaFileService extends IService<MediaFileEntity> {

    /**
     * 创建文件夹
     * @param folderForm 文件夹创建表单
     * @param userId 创建者ID
     * @return 操作结果消息，空字符串表示成功
     */
    String createFolder(CreateFolderForm folderForm, Long userId);

    /**
     * 上传单文件
     * @param uploadForm 上传文件表单
     * @param userId 上传者ID
     * @return 操作结果消息，空字符串表示成功
     */
    String uploadFile(UploadFileForm uploadForm, Long userId);

    /**
     * 获取文件列表（返回VO）
     * @param fileListForm
     * @return 文件VO列表
     */
    List<MediaFileVO> getFileList(FileListForm fileListForm);

    /**
     * 获取文件夹树形结构
     * @return 文件夹树列表
     */
    List<FolderTreeNodeVO> getFolderTree();

    /**
     * 文件/文件夹重命名
     * @param renameForm 重命名表单
     * @param userId 操作人ID
     * @return 操作结果消息，空字符串表示成功
     */
    String renameFile(RenameFileForm renameForm, Long userId);

    /**
     * 批量移动文件/文件夹
     * @param moveForm 移动表单
     * @param userId 操作人ID
     * @return 操作结果消息，空字符串表示成功
     */
    String batchMoveFiles(MoveFilesForm moveForm, Long userId);

    /**
     * 批量删除文件/文件夹
     * @param deleteForm 删除表单
     * @param userId 操作人ID
     * @return 操作结果消息，空字符串表示成功
     */
    String batchDeleteFiles(DeleteFilesForm deleteForm, Long userId);

    /**
     * 预览文件(图片/视频)
     * @param id 文件ID
     * @param response 响应对象
     */
    void previewFile(Long id, HttpServletResponse response);

    /**
     * 下载文件
     *
     * @param id       文件ID
     * @param response
     * @return 文件输入流
     */
    void downloadFile(Long id, HttpServletResponse response);

    /**
     * 获取文件资源（用于预览）
     * @param fileId 文件ID
     * @return 文件资源信息
     */
    FileResource getFileResource(Long fileId);

    /**
     * 获取文件详情
     * @param id 文件ID
     * @return 文件详情
     */
    MediaFileDetailVO getFileDetail(Long id);

    /**
     * 获取媒体空间使用情况
     * @return 空间使用情况VO
     */
    SpaceUsageVO getSpaceUsage();

    /**
     * 上传任务文件
     * @param uploadTaskFileForm 上传任务文件表单
     * @return 操作结果消息，空字符串表示成功
     */
    String uploadTaskFile(UploadTaskFileForm uploadTaskFileForm);

    /**
     * 获取文件缩略图
     * @param id 文件ID
     * @param response 响应对象
     */
    void getThumbnail(Long id, HttpServletResponse response);

    /**
     * 上传实时任务文件
     * @param form 上传实时任务文件表单
     * @return 操作结果消息，空字符串表示成功
     */
    String uploadRealtimeTaskFile(UploadRealtimeTaskFileForm form);

}