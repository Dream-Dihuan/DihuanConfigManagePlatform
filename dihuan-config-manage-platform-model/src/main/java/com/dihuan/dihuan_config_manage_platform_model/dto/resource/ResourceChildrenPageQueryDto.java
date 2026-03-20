package com.dihuan.dihuan_config_manage_platform_model.dto.resource;

import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资源树子项分页查询（POST JSON Body，接口 {@code POST /api/scope/resource/children/page}）
 *
 * @author 迪幻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "资源子项分页查询参数")
public class ResourceChildrenPageQueryDto {

    /**
     * 虚拟根节点 ID：与 {@code parentType} 组合表示根级/平面列表（非真实工作域主键）
     */
    public static final long VIRTUAL_ROOT_PARENT_ID = 0L;

    @Schema(description = "父资源ID，必传。传 0 表示虚拟根：parentType 省略或 WORKSPACE=我的工作域；PROJECT/APPLICATION 见枚举", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long parentId;

    @Schema(description = "父容器类型，ScopeTypeEnum；JSON 传整型码（与枚举 code 一致）。省略且 parentId>0 时由服务端推断；parentId=0 时仅允许省略、WORKSPACE/PROJECT/APPLICATION（禁止 FOLDER）；不得传 0")
    private ScopeTypeEnum parentType;

    @Schema(description = "当前页，从 1 开始", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long current;

    @Schema(description = "每页条数，最大 100", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long size;

    @Schema(description = "子项种类过滤，ResourceKindEnum；JSON 传整型码。省略或 0 表示不限定（非法码由反序列化抛错；与返回体冲突时业务层 456）")
    private ResourceKindEnum childType;

    @Schema(description = "可选，按子项名称模糊匹配。父为工作域/项目/应用时走各业务分页；父为文件夹且带 name 时拉全量子边后内存匹配（子项很多请慎用）")
    private String name;
}
