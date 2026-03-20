package com.dihuan.dihuan_config_manage_platform_scope.service;

import com.dihuan.dihuan_config_manage_platform_model.dto.resource.CreateFolderDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.DeleteFolderDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.UpdateFolderDto;
import com.dihuan.dihuan_config_manage_platform_model.vo.resource.FolderVo;

/**
 * 资源树文件夹维护
 *
 * @author 迪幻
 */
public interface FolderService {

    FolderVo createFolder(CreateFolderDto dto);

    FolderVo updateFolder(UpdateFolderDto dto);

    void deleteFolder(DeleteFolderDto dto);
}
