package com.skydss.aviation.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.aviation.domain.form.*;
import com.skydss.aviation.domain.vo.AirlineVO;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.system.api.model.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.aviation.service.IAirlineService;
import com.skydss.common.core.web.controller.BaseController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;

/**
 * @author yjh
 * @since 2025-06-24
 */
@RestController
@Tag(name = "航线管理模块", description = "提供航线增删改查接口")
public class AirlineController extends BaseController {

    @Autowired
    private IAirlineService airlineService;

    @Operation(summary = "分页查询航线")
    @Log(title = "航线管理", businessType = BusinessType.OTHER)
    @PostMapping("/airline/list")
    public AjaxResult list(@RequestBody AirlineQueryForm airlineForm) {
        if (airlineForm.getPage() == null || airlineForm.getPage() < 1) {
            airlineForm.setPage(1);
        }
        if (airlineForm.getSize() == null || airlineForm.getSize() < 1) {
            airlineForm.setSize(20);
        }
        IPage<AirlineVO> list = airlineService.list(airlineForm);
        return success(list);
    }

    @Operation(summary = "查询所有启用航线")
    @Log(title = "航线管理", businessType = BusinessType.OTHER)
    @GetMapping("/airline/listAllEnabled")
    public AjaxResult listAllEnabled() {
        List<AirlineVO> list = airlineService.listAll();
        return success(list);
    }

    @Operation(summary = "获取航线详细信息")
    @GetMapping("/airline/{id}")
    public AjaxResult getInfoById(@PathVariable("id") Integer id){
        AirlineVO airlineVO = airlineService.getInfoById(id);
        return success(airlineVO);
    }

    @Operation(summary = "添加航线")
    @Log(title = "航线管理", businessType = BusinessType.INSERT)
    @PostMapping("/airline/add")
    public AjaxResult add(@RequestBody @Valid AirlineAddForm airlineForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = airlineService.add(airlineForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新航线")
    @Log(title = "航线管理", businessType = BusinessType.UPDATE)
    @PutMapping("/airline/update")
    public AjaxResult update(@RequestBody @Valid AirlineUpdateForm airlineForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = airlineService.update(airlineForm, user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "更新航线状态")
    @Log(title = "航线管理", businessType = BusinessType.UPDATE)
    @PutMapping("/airline/updateStatus")
    public AjaxResult updateStatus(@RequestBody @Valid StatusForm statusForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = airlineService.updateStatus(statusForm.getId(), statusForm.getStatus(), user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "重命名")
    @Log(title = "航线管理", businessType = BusinessType.UPDATE)
    @PutMapping("/airline/updateName")
    public AjaxResult updateName(@RequestBody @Valid UpdateNameForm updateNameForm) {
        LoginUser user = SecurityUtils.getLoginUser();
        String result = airlineService.updateName(updateNameForm.getId(), updateNameForm.getName(), user.getUserid());
        return result.isEmpty() ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "使用Excel导入航线")
    @Log(title = "航线管理", businessType = BusinessType.IMPORT)
    @PostMapping("/airline/importAirlineByExcel")
    public AjaxResult importAirlineByExcel(@RequestParam MultipartFile file) {
        LoginUser user = SecurityUtils.getLoginUser();
        return airlineService.importAirlineByExcel(file, user.getUserid());
    }

    @Operation(summary = "下载航线导入模板")
    @Log(title = "航线管理", businessType = BusinessType.EXPORT)
    @GetMapping("/airline/downloadImportTemplate")
    public void downloadImportTemplate(HttpServletResponse response) {
        airlineService.downloadImportTemplate(response);
    }

    @Operation(summary = "获取航线导入模板下载地址")
    @Log(title = "航线管理", businessType = BusinessType.EXPORT)
    @GetMapping("/airline/getTemplateDownloadUrl")
    public AjaxResult getTemplateDownloadUrl() {
//        String downloadUrl = "http://192.168.1.107:9000/skydss/2025/08/13/%E8%88%AA%E7%BA%BF%E5%AF%BC%E5%85%A5%E6%A8%A1%E6%9D%BF.xlsx";
        String downloadUrl = "https://192.168.1.107/prod-api/aviation/airline/downloadImportTemplate";
        HashMap<String, Object> data = new HashMap<>();
        data.put("downloadUrl", downloadUrl);
        return AjaxResult.success("操作成功", data);
    }
}
