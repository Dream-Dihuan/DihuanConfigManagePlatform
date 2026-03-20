package com.dihuan.dihuan_config_manage_platform_scope.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ApplicationInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 应用 Mapper
 *
 * @author 迪幻
 */
public interface ApplicationMapper extends BaseMapper<ApplicationInfo> {

    @Select("<script>"
            + "SELECT a.id, a.project_id, a.name, a.description, a.announcement, a.logo_url, a.create_id, "
            + "a.create_time, a.update_time, a.is_delete "
            + "FROM application_info a INNER JOIN scope_membership m ON m.scope_id = a.id AND m.scope_type = 3 "
            + "AND m.user_id = #{userId} AND m.is_delete = 0 "
            + "WHERE a.is_delete = 0 "
            + "<if test='projectId != null'>AND a.project_id = #{projectId}</if> "
            + "ORDER BY a.update_time DESC"
            + "</script>")
    IPage<ApplicationInfo> selectPageByMemberUserId(Page<ApplicationInfo> page,
                                                    @Param("userId") Long userId,
                                                    @Param("projectId") Long projectId);
}
