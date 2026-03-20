package com.dihuan.dihuan_config_manage_platform_scope.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ProjectInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 项目 Mapper
 *
 * @author 迪幻
 */
public interface ProjectMapper extends BaseMapper<ProjectInfo> {

    @Select("<script>"
            + "SELECT p.id, p.workspace_id, p.name, p.description, p.announcement, p.logo_url, p.create_id, "
            + "p.create_time, p.update_time, p.is_delete "
            + "FROM project_info p INNER JOIN scope_membership m ON m.scope_id = p.id AND m.scope_type = 2 "
            + "AND m.user_id = #{userId} AND m.is_delete = 0 "
            + "WHERE p.is_delete = 0 "
            + "<if test='workspaceId != null'>AND p.workspace_id = #{workspaceId}</if> "
            + "ORDER BY p.update_time DESC"
            + "</script>")
    IPage<ProjectInfo> selectPageByMemberUserId(Page<ProjectInfo> page,
                                                 @Param("userId") Long userId,
                                                 @Param("workspaceId") Long workspaceId);
}
