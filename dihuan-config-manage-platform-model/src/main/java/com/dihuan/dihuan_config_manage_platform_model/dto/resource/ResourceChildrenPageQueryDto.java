package com.dihuan.dihuan_config_manage_platform_model.dto.resource;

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

    @Schema(description = "父资源ID，必传。传 0 表示虚拟根：parentType 省略或 1=我的工作域；parentType=2=全部项目；parentType=3=全部应用", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long parentId;

    @Schema(description = "父资源种类，同 ResourceKindEnum；不得为 0。省略：parentId>0 时由服务端按库表推断；parentId=0 且省略或 1 表示根级工作域列表")
    private Integer parentType;

    @Schema(description = "当前页，从 1 开始", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long current;

    @Schema(description = "每页条数，最大 100", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long size;

    @Schema(description = "可选，子项种类过滤；0 或省略表示不限定（默认列出该父下允许的子类型）")
    private Integer childType;

    @Schema(description = "可选，按子项名称模糊匹配（LIKE）")
    private String name;
}
