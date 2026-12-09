package org.metadatacenter.server.security.model.user;

import org.jspecify.annotations.Nullable;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CedarUserRole {
  DEFAULT_USER("defaultUser"),
  TEMPLATE_CREATOR("templateCreator"),
  METADATA_CREATOR("metadataCreator"),
  USER_ADMINISTRATOR("userAdministrator"),
  GROUP_ADMINISTRATOR("groupAdministrator"),
  GROUP_PRIVILEGED_ADMINISTRATOR("groupPrivilegedAdministrator"),
  FILESYSTEM_ADMINISTRATOR("filesystemAdministrator"),
  CATEGORY_ADMINISTRATOR("categoryAdministrator"),
  CATEGORY_PRIVILEGED_ADMINISTRATOR("categoryPrivilegedAdministrator"),
  ARTIFACT_PRIVILEGED_ADMINISTRATOR("artifactPrivilegedAdministrator"),
  SEARCH_REINDEXER("searchReindexer"),
  PROCESS_MESSAGE_SENDER("processMessageSender"),
  MONITOR_MANAGER("monitorManager");

  private final String value;

  CedarUserRole(String value) {
    this.value = value;
  }

  @JsonValue
  public String getValue() {
    return value;
  }

  @JsonCreator
  public static @Nullable CedarUserRole forValue(String value) {
    for (CedarUserRole t : values()) {
      if (t.getValue().equals(value)) {
        return t;
      }
    }
    return null;
  }

}
