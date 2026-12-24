package org.metadatacenter.server.security.model.user;

import org.jspecify.annotations.Nullable;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CedarSuperRole {
  NORMAL("normal"),
  BUILT_IN_ADMIN("builtInAdmin"),
  // Read access to the Monitor and nothing else, held alongside NORMAL: before it, reading the
  // Monitor meant holding every administrative role.
  MONITOR_VIEWER("monitorViewer"),
  // Category administration in the browser and nothing else, held alongside NORMAL: lets named
  // human accounts create top-level roots and manage categories without holding every admin role.
  CATEGORY_ADMIN("categoryAdmin");

  private final String value;

  CedarSuperRole(String value) {
    this.value = value;
  }

  @JsonValue
  public String getValue() {
    return value;
  }

  @JsonCreator
  public static @Nullable CedarSuperRole forValue(String value) {
    for (CedarSuperRole t : values()) {
      if (t.getValue().equals(value)) {
        return t;
      }
    }
    return null;
  }

}
