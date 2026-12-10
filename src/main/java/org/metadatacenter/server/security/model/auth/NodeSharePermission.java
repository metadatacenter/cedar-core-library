package org.metadatacenter.server.security.model.auth;

import org.jspecify.annotations.Nullable;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

public enum NodeSharePermission {

  READ(Type.READ),
  WRITE(Type.WRITE),
  NONE(Type.NONE);

  public static class Type {
    public static final String READ = "read";
    public static final String WRITE = "write";
    public static final @Nullable String NONE = null;
  }

  private final @Nullable String value;

  NodeSharePermission(@Nullable String value) {
    this.value = value;
  }

  @JsonValue
  public @Nullable String getValue() {
    return value;
  }

  @JsonCreator
  public static NodeSharePermission forValue(@Nullable String type) {
    for (NodeSharePermission t : values()) {
      // Objects.equals is null-safe both ways: NONE's value is deliberately null, so a plain
      // t.getValue().equals(type) throws when the loop reaches NONE. A null or unknown input now maps
      // to NONE (matching NONE's null value, or falling through to the return below) instead of NPEing.
      if (Objects.equals(t.getValue(), type)) {
        return t;
      }
    }
    return NONE;
  }
}
