package com.dihuan.dihuan_config_manage_platform_scope;

import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResourceKindEnumTest {

    @Test
    void fromCode_matchesScopeTypes() {
        assertNull(ResourceKindEnum.fromCode(null));
        assertNull(ResourceKindEnum.fromCode(0));
        assertNull(ResourceKindEnum.fromCode(99));
        assertEquals(ResourceKindEnum.WORKSPACE, ResourceKindEnum.fromCode(1));
        assertEquals(ResourceKindEnum.PROJECT, ResourceKindEnum.fromCode(2));
        assertEquals(ResourceKindEnum.APPLICATION, ResourceKindEnum.fromCode(3));
        assertEquals(ResourceKindEnum.CONFIGURATION, ResourceKindEnum.fromCode(4));
    }

    @Test
    void scopeTypeRoundTrip() {
        assertEquals(ScopeTypeEnum.WORKSPACE, ResourceKindEnum.WORKSPACE.toScopeTypeOrNull());
        assertEquals(ScopeTypeEnum.PROJECT, ResourceKindEnum.PROJECT.toScopeTypeOrNull());
        assertEquals(ScopeTypeEnum.APPLICATION, ResourceKindEnum.APPLICATION.toScopeTypeOrNull());
        assertNull(ResourceKindEnum.CONFIGURATION.toScopeTypeOrNull());
        assertEquals(ResourceKindEnum.PROJECT, ResourceKindEnum.fromScopeType(ScopeTypeEnum.PROJECT));
    }
}
