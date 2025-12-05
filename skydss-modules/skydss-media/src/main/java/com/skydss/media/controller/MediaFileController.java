package com.skydss.media.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.media.domain.form.*;
import com.skydss.media.domain.vo.*;
import com.skydss.media.service.IMediaFileService;
import com.skydss.system.api.model.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 媒体文件管理控制器
 * @author yuejh
 * @since 2025-08-27
 */
@Slf4j
@RestController
@Tag(name = "媒体文件管理模块", description = "提供媒体文件和文件夹的管理接口")
public class MediaFileController extends BaseController {

    @Autowired
    private IMediaFileService mediaFileService;

    @Operation(summary = "新建文件夹")
    @Log(title = "媒体文件管理", businessType = BusinessType.INSERT)
    @PostMapping("/file/folder/create")
    public AjaxResult createFolder(@RequestBody @Valid CreateFolderForm createFolderForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = mediaFileService.createFolder(createFolderForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success("操作成功") : AjaxResult.error(result);
    }

    @Operation(summary = "上传单文件")
    @Log(title = "媒体文件管理", businessType = BusinessType.IMPORT)
    @PostMapping("/file/upload")
    public AjaxResult uploadFile(@Valid UploadFileForm uploadForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = mediaFileService.uploadFile(uploadForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success("操作成功") : AjaxResult.error(result);
    }

    @Operation(summary = "获取文件列表")
    @Log(title = "媒体文件管理", businessType = BusinessType.OTHER)
    @PostMapping("/files")  // 变更为POST请求
    public AjaxResult getFileList(@RequestBody @Valid FileListForm fileListForm) {  // 使用表单接收参数
        List<MediaFileVO> fileList = mediaFileService.getFileList(fileListForm);
        Map<String, List<MediaFileVO>> data = Map.of("records", fileList);
        return AjaxResult.success("操作成功", data);
    }

    @Operation(summary = "获取文件夹树")
    @Log(title = "媒体文件管理", businessType = BusinessType.OTHER)
    @GetMapping("/file/folder/tree")
    public AjaxResult getFolderTree() {
        List<FolderTreeNodeVO> folderTree = mediaFileService.getFolderTree();
        return AjaxResult.success("操作成功", folderTree);
    }

    @Operation(summary = "文件/文件夹重命名")
    @Log(title = "媒体文件管理", businessType = BusinessType.UPDATE)
    @PutMapping("/file/rename")
    public AjaxResult renameFile(@RequestBody @Valid RenameFileForm renameForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = mediaFileService.renameFile(renameForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success("修改成功") : AjaxResult.error(result);
    }

    @Operation(summary = "批量移动文件/文件夹")
    @Log(title = "媒体文件管理", businessType = BusinessType.UPDATE)
    @PostMapping("/file/move")
    public AjaxResult batchMoveFiles(@RequestBody @Valid MoveFilesForm moveForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = mediaFileService.batchMoveFiles(moveForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success("操作成功") : AjaxResult.error(result);
    }

    @Operation(summary = "批量删除文件/文件夹")
    @Log(title = "媒体文件管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/file/delete")
    public AjaxResult batchDeleteFiles(@RequestBody @Valid DeleteFilesForm deleteForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = mediaFileService.batchDeleteFiles(deleteForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success("操作成功") : AjaxResult.error(result);
    }

    @Operation(summary = "预览图片/视频文件")
    @Log(title = "媒体文件管理", businessType = BusinessType.OTHER)
    @GetMapping("/file/preview")
    public void previewFile(
            @RequestParam @NotNull(message = "文件ID不能为空") Long id,
            HttpServletResponse response) {
        System.out.println("预览文件111111111");
        mediaFileService.previewFile(id, response);
    }

    @Operation(summary = "下载文件(单个下载)")
    @Log(title = "媒体文件管理", businessType = BusinessType.EXPORT)
    @GetMapping("/file/download")
    public void downloadFile(
            @RequestParam @NotNull(message = "文件ID不能为空") Long id,
            HttpServletResponse response) {
        mediaFileService.downloadFile(id, response);
    }

    @Operation(summary = "查询文件详情")
    @Log(title = "媒体文件管理", businessType = BusinessType.SEARCH)
    @GetMapping("/file/{id}")
    public AjaxResult getFileDetail(
            @PathVariable @NotNull(message = "文件ID不能为空") Long id) {
        MediaFileDetailVO fileDetail = mediaFileService.getFileDetail(id);
        return fileDetail == null ? AjaxResult.warn("文件/文件夹不存在或已被删除") : AjaxResult.success("操作成功", fileDetail);
    }

    @Operation(summary = "获取媒体空间使用情况")
    @Log(title = "媒体文件管理", businessType = BusinessType.OTHER)
    @GetMapping("/file/space")
    public AjaxResult getSpaceUsage() {
        SpaceUsageVO spaceUsage = mediaFileService.getSpaceUsage();
        return AjaxResult.success("操作成功", spaceUsage);
    }

    @Operation(summary = "上传任务文件")
    @Log(title = "媒体文件管理", businessType = BusinessType.IMPORT)
    @PostMapping("/file/upload/task")
    public AjaxResult uploadTaskFile(@Valid UploadTaskFileForm uploadTaskFileForm) {
        String result = mediaFileService.uploadTaskFile(uploadTaskFileForm);
        return result.isEmpty() ? AjaxResult.success("上传成功") : AjaxResult.error(result);
    }

    @Operation(summary = "上传实时任务文件（照片/视频）并关联任务")
    @Log(title = "媒体文件管理", businessType = BusinessType.IMPORT)
    @PostMapping("/file/upload/realtimeTask")
    public AjaxResult uploadRealtimeTaskFile(@Valid UploadRealtimeTaskFileForm form) {
        log.info("上传实时任务文件", form);
        String result = mediaFileService.uploadRealtimeTaskFile(form);
        return result.isEmpty() ? AjaxResult.success("上传成功") : AjaxResult.error(result);
    }

    @Operation(summary = "获取文件缩略图")
    @Log(title = "媒体文件管理", businessType = BusinessType.OTHER)
    @GetMapping("/file/thumbnail")
    public void getThumbnail(
            @RequestParam @NotNull(message = "文件ID不能为空") Long id,
            HttpServletResponse response) {
        mediaFileService.getThumbnail(id, response);
    }

}