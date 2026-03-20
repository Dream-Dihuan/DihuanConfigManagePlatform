package com.dihuan.dihuan_config_manage_platform_scope;

import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResourceKindEnumTest {

    @Test
    void fromCode_matchesScopeTypes() {
        assertNull(ResourceKindEnum.fromCode(null));
        assertNull(ResourceKindEnum.fromCode(0));
        assertThrows(IllegalArgumentException.class, () -> ResourceKindEnum.fromCode(99));
        assertEquals(ResourceKindEnum.WORKSPACE, ResourceKindEnum.fromCode(1));
        assertEquals(ResourceKindEnum.PROJECT, ResourceKindEnum.fromCode(2));
        assertEquals(ResourceKindEnum.APPLICATION, ResourceKindEnum.fromCode(3));
        assertEquals(ResourceKindEnum.FOLDER, ResourceKindEnum.fromCode(4));
        assertEquals(ResourceKindEnum.CONFIGURATION, ResourceKindEnum.fromCode(5));
    }

    @Test
    void fromCodeOrNull_lenient() {
        assertNull(ResourceKindEnum.fromCodeOrNull(null));
        assertNull(ResourceKindEnum.fromCodeOrNull(0));
        assertNull(ResourceKindEnum.fromCodeOrNull(99));
        assertEquals(ResourceKindEnum.WORKSPACE, ResourceKindEnum.fromCodeOrNull(1));
    }

    @Test
    void scopeTypeRoundTrip() {
        assertEquals(ScopeTypeEnum.WORKSPACE, ResourceKindEnum.WORKSPACE.toScopeTypeOrNull());
        assertEquals(ScopeTypeEnum.PROJECT, ResourceKindEnum.PROJECT.toScopeTypeOrNull());
        assertEquals(ScopeTypeEnum.APPLICATION, ResourceKindEnum.APPLICATION.toScopeTypeOrNull());
        assertEquals(ScopeTypeEnum.FOLDER, ResourceKindEnum.FOLDER.toScopeTypeOrNull());
        assertNull(ResourceKindEnum.CONFIGURATION.toScopeTypeOrNull());
        assertEquals(ResourceKindEnum.PROJECT, ResourceKindEnum.fromScopeType(ScopeTypeEnum.PROJECT));
        assertEquals(ResourceKindEnum.FOLDER, ResourceKindEnum.fromScopeType(ScopeTypeEnum.FOLDER));
    }
}
