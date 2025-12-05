package com.skydss.file.controller;

import com.skydss.common.core.domain.R;
import com.skydss.common.core.utils.file.FileUtils;
import com.skydss.file.config.MinioConfig;
import com.skydss.file.service.ISysFileService;
import com.skydss.system.api.domain.SysFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件请求处理
 *
 * @author skydss
 */
@RestController
public class SysFileController
{
    private static final Logger log = LoggerFactory.getLogger(SysFileController.class);

    private final ISysFileService sysFileService;

    @Autowired
    private MinioConfig minioConfig;

    @Autowired
    public SysFileController(ISysFileService sysFileService) {
        this.sysFileService = sysFileService;
    }
    /**
     * 文件上传请求
     */
    @PostMapping("upload")
    public R<SysFile> upload(MultipartFile file)
    {
        try
        {
           // assertAllowed(file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
            // 上传并返回访问地址
            String url = sysFileService.uploadFile(file);
            SysFile sysFile = new SysFile();
            sysFile.setName(FileUtils.getName(url));
            sysFile.setUrl(minioConfig.getUrl());
            return R.ok(sysFile);
        }
        catch (Exception e)
        {
            log.error("上传文件失败", e);
            return R.fail(e.getMessage());
        }
    }
}