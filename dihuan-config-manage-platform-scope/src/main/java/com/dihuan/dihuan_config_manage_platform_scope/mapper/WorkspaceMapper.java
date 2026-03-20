package com.dihuan.dihuan_config_manage_platform_scope.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 工作域 Mapper
 *
 * @author 迪幻
 */
public interface WorkspaceMapper extends BaseMapper<WorkspaceInfo> {

    @Select("<script>"
            + "SELECT w.id, w.name, w.description, w.announcement, w.logo_url, w.creator_id, w.create_time, w.update_time, w.is_delete "
            + "FROM workspace_info w INNER JOIN scope_membership m ON m.scope_id = w.id AND m.scope_type = 1 AND m.user_id = #{userId} AND m.is_delete = 0 "
            + "WHERE w.is_delete = 0 "
            + "<if test='name != null and name.length() gt 0'>AND w.name LIKE CONCAT('%', #{name}, '%')</if> "
            + "ORDER BY w.update_time DESC"
            + "</script>")
    IPage<WorkspaceInfo> selectPageByMemberUserId(Page<WorkspaceInfo> page,
                                                 @Param("userId") Long userId,
                                                 @Param("name") String name);
}
