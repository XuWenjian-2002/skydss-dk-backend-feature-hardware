package com.skydss.aviation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.aviation.domain.entity.AirlineEntity;
import com.skydss.aviation.domain.form.AirlineAddForm;
import com.skydss.aviation.domain.form.AirlineQueryForm;
import com.skydss.aviation.domain.form.AirlineUpdateForm;
import com.skydss.aviation.domain.vo.AirlineVO;
import com.skydss.common.core.web.domain.AjaxResult;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 航线表
 *
 * @author yjh 
 * @since 2025-06-24
 */
public interface IAirlineService extends IService<AirlineEntity> {

    IPage<AirlineVO> list(AirlineQueryForm airlineForm);

    List<AirlineVO> listAll();

    String add(AirlineAddForm airlineForm, Long userId);

    String update(AirlineUpdateForm airlineForm, Long userId);

    String updateStatus(Long id, Integer status, Long userId);

    String updateName(Long id, String name, Long userid);

    AjaxResult importAirlineByExcel(MultipartFile file, Long userId);

    void downloadImportTemplate(HttpServletResponse response);

    AirlineVO getInfoById(Integer id);

}