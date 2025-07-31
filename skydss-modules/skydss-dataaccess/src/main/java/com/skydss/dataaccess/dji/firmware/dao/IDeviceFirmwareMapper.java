package com.skydss.dataaccess.dji.firmware.dao;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skydss.dataaccess.dji.firmware.model.entity.DeviceFirmwareEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @version 1.2
 */
public interface IDeviceFirmwareMapper extends BaseMapper<DeviceFirmwareEntity> {
    String sql = "<script> \n" +
                "SELECT \n" +
                "  * \n" +
                "from \n" +
                "  (\n" +
                "    select \n" +
                "      a.id, \n" + // 假设 id 是 DeviceFirmwareEntity 的一个字段
                "      a.firmware_id, \n" +
                "      a.workspace_id, \n" +
                "      a.firmware_version, \n" +
                "      a.object_key, \n" +
                "      a.file_name, \n" +
                "      a.file_size, \n" +
                "      a.file_md5, \n" +
                "      a.release_date, \n" +
                "      a.release_note, \n" +
                "      a.status, \n" +
                "      string_agg(b.device_name, ', ') as device_name \n" +
                "    from \n" +
                "      manage_device_firmware a \n" +
                "      join manage_firmware_model b on a.firmware_id = b.firmware_id \n" +
                "   <if test='device_name != null and device_name != \"\"'> \n" +
                "       and b.device_name = #{device_name} \n" +
                "   </if> \n" +
                "   group by a.id, a.firmware_id, a.workspace_id, a.firmware_version, a.status \n" +
                "  ) c ${ew.customSqlSegment} \n";

    @Select(sql + "</script>")
    Page<DeviceFirmwareEntity> selectPage(Page page, @Param(Constants.WRAPPER) Wrapper<DeviceFirmwareEntity> wrapper, @Param("device_name") String deviceName);

    @Select(sql + " limit 1 </script>")
    DeviceFirmwareEntity selectOne(@Param(Constants.WRAPPER)Wrapper<DeviceFirmwareEntity> wrapper, @Param("device_name") String deviceName);
}
