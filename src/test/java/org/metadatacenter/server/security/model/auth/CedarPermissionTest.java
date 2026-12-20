package org.metadatacenter.server.security.model.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.metadatacenter.model.CedarResourceType;
import org.metadatacenter.server.security.model.user.CedarUser;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The permission the resource server demands before it creates or updates an artifact of each type,
 * and before it publishes or drafts a versioned one. The version commands refuse a type that selects
 * no versioned permission with a 400, so an instance, which has no versions, must select none.
 */
class CedarPermissionTest {

  private static final Set<CedarResourceType> VERSIONED = Set.of(CedarResourceType.FIELD,
      CedarResourceType.ELEMENT, CedarResourceType.TEMPLATE, CedarResourceType.VALUE_CONSTRAINT);

  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void eachArtifactTypeSelectsItsOwnCreateAndUpdatePermissions(CedarResourceType type) {
    CedarPermission expectedCreate = switch (type) {
      case FIELD -> CedarPermission.TEMPLATE_FIELD_CREATE;
      case ELEMENT -> CedarPermission.TEMPLATE_ELEMENT_CREATE;
      case TEMPLATE -> CedarPermission.TEMPLATE_CREATE;
      case INSTANCE -> CedarPermission.TEMPLATE_INSTANCE_CREATE;
      case VALUE_CONSTRAINT -> CedarPermission.VALUE_CONSTRAINT_CREATE;
      default -> null;
    };
    CedarPermission expectedUpdate = switch (type) {
      case FIELD -> CedarPermission.TEMPLATE_FIELD_UPDATE;
      case ELEMENT -> CedarPermission.TEMPLATE_ELEMENT_UPDATE;
      case TEMPLATE -> CedarPermission.TEMPLATE_UPDATE;
      case INSTANCE -> CedarPermission.TEMPLATE_INSTANCE_UPDATE;
      case VALUE_CONSTRAINT -> CedarPermission.VALUE_CONSTRAINT_UPDATE;
      default -> null;
    };

    assertEquals(expectedCreate, CedarPermission.getCreateForArtifactType(type), "create");
    assertEquals(expectedUpdate, CedarPermission.getUpdateForArtifactType(type), "update");
    assertEquals(VERSIONED.contains(type) ? expectedUpdate : null,
        CedarPermission.getUpdateForVersionedArtifactType(type), "versioned update");
  }

  /**
   * A user's record lists the permissions the user holds by these names, so a name is stored data.
   * A user holds a permission exactly when its name is listed.
   */
  @ParameterizedTest
  @EnumSource(CedarPermission.class)
  void eachPermissionNameJoinsItsResourceTypeAndAccessType(CedarPermission permission) {
    assertEquals("permission_" + permission.getResourceType() + "_" + permission.getAccessType(),
        permission.getPermissionName());
    assertFalse(permission.getResourceType().isEmpty());
    assertFalse(permission.getAccessType().isEmpty());
  }

  /**
   * The stored names of the value-constraint permissions. A role and grant migration adds exactly these
   * names, so a change to one strands every user record that holds it.
   */
  @Test
  void valueConstraintPermissionsHaveTheirStoredNames() {
    assertEquals("permission_value-constraint_create", CedarPermission.VALUE_CONSTRAINT_CREATE.getPermissionName());
    assertEquals("permission_value-constraint_read", CedarPermission.VALUE_CONSTRAINT_READ.getPermissionName());
    assertEquals("permission_value-constraint_update", CedarPermission.VALUE_CONSTRAINT_UPDATE.getPermissionName());
    assertEquals("permission_value-constraint_delete", CedarPermission.VALUE_CONSTRAINT_DELETE.getPermissionName());
    assertEquals(org.metadatacenter.error.CedarErrorReasonKey.UNSUPPORTED_OPERATOR,
        org.metadatacenter.error.CedarErrorReasonKey.fromCode("unsupportedOperator"));
    assertEquals(org.metadatacenter.error.CedarErrorReasonKey.UNSUPPORTED_OPERATOR,
        org.metadatacenter.error.CedarErrorReasonKey.fromCode("unsupported-operator"));
  }

  /** Adding the value-constraint permissions renamed none of the permissions users already hold. */
  @Test
  void existingPermissionNamesAreUnchanged() {
    assertEquals("permission_field_create", CedarPermission.TEMPLATE_FIELD_CREATE.getPermissionName());
    assertEquals("permission_field_read", CedarPermission.TEMPLATE_FIELD_READ.getPermissionName());
    assertEquals("permission_field_update", CedarPermission.TEMPLATE_FIELD_UPDATE.getPermissionName());
    assertEquals("permission_field_delete", CedarPermission.TEMPLATE_FIELD_DELETE.getPermissionName());
    assertEquals("permission_element_create", CedarPermission.TEMPLATE_ELEMENT_CREATE.getPermissionName());
    assertEquals("permission_template_create", CedarPermission.TEMPLATE_CREATE.getPermissionName());
    assertEquals("permission_instance_create", CedarPermission.TEMPLATE_INSTANCE_CREATE.getPermissionName());
  }

  /** Every permission name is distinct, so a stored name selects exactly one permission. */
  @Test
  void permissionNamesAreDistinct() {
    Set<String> names = new HashSet<>();
    for (CedarPermission permission : CedarPermission.values()) {
      assertTrue(names.add(permission.getPermissionName()), permission.getPermissionName());
    }
  }

  /** A user who holds only the field permissions gains nothing on a value constraint. */
  @Test
  void fieldPermissionsDoNotStandInForValueConstraintPermissions() {
    CedarUser user = new CedarUser();
    user.setPermissions(List.of(CedarPermission.TEMPLATE_FIELD_CREATE.getPermissionName(),
        CedarPermission.TEMPLATE_FIELD_UPDATE.getPermissionName()));

    assertFalse(user.has(CedarPermission.getCreateForArtifactType(CedarResourceType.VALUE_CONSTRAINT)));
    assertFalse(user.has(CedarPermission.getUpdateForArtifactType(CedarResourceType.VALUE_CONSTRAINT)));
    assertTrue(user.has(CedarPermission.getCreateForArtifactType(CedarResourceType.FIELD)));
  }
}
