package org.metadatacenter.server.security.model.auth;

import org.jspecify.annotations.Nullable;
import io.swagger.v3.oas.annotations.media.Schema;
import org.metadatacenter.server.security.model.permission.resource.ResourceRole;

public abstract class CedarNodePermission {

  protected ResourceRole role;
  protected static final String KEY_SEPARATOR = "|";

  @SuppressWarnings("NullAway.Init")
  public CedarNodePermission() {
  }

  protected abstract String getObjectId();

  @Schema(name = "role", requiredMode = Schema.RequiredMode.REQUIRED,
      description = "The role the grant confers.")
  public ResourceRole getRole() {
    return role;
  }

  public void setRole(ResourceRole role) {
    this.role = role;
  }

  public String getKey() {
    return getKey(getObjectId(), role);
  }

  public static String getKey(String objectId, ResourceRole role) {
    return objectId + KEY_SEPARATOR + role.getValue();
  }

  public static @Nullable String getId(String key) {
    if (key != null) {
      int pos = key.indexOf(KEY_SEPARATOR);
      if (pos != -1) {
        return key.substring(0, pos);
      }
    }
    return null;
  }
}
