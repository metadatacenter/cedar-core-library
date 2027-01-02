package org.metadatacenter.server.security.model.auth;

import org.junit.jupiter.api.Test;
import org.metadatacenter.id.CedarTemplateId;
import org.metadatacenter.server.security.model.permission.resource.ResourceRole;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CedarNodeMaterializedPermissionsTest {

  @Test
  void storesMaterializedAndDirectUserRolesSeparately() {
    var id = CedarTemplateId.build("https://repo.metadatacenter.org/templates/11111111-1111-1111-1111-111111111111");
    var permissions = new CedarNodeMaterializedPermissions(id, NodeSharePermission.READ);
    assertEquals(id.getId(), permissions.getId());
    assertEquals(NodeSharePermission.READ, permissions.getEverybodyPermission());
    assertTrue(permissions.getUserRoles().isEmpty());
    assertTrue(permissions.getDirectUserRoles().isEmpty());
    assertTrue(permissions.getGroupRoles().isEmpty());

    permissions.setUserRole("user-1", ResourceRole.MANAGER);
    permissions.setUserRole("user-2", ResourceRole.VIEWER);
    permissions.setDirectUserRole("user-2", ResourceRole.VIEWER);
    permissions.setGroupRole("group-1", ResourceRole.EDITOR);

    assertEquals(Map.of("user-1", ResourceRole.MANAGER, "user-2", ResourceRole.VIEWER), permissions.getUserRoles());
    assertEquals(Map.of("user-2", ResourceRole.VIEWER), permissions.getDirectUserRoles());
    assertEquals(Map.of("group-1", ResourceRole.EDITOR), permissions.getGroupRoles());
    assertEquals("user-2|viewer", CedarNodeMaterializedPermissions.getKey("user-2", ResourceRole.VIEWER));
  }
}
