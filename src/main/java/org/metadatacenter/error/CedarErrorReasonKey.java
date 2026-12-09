package org.metadatacenter.error;

import org.jspecify.annotations.Nullable;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CedarErrorReasonKey {

  NONE(null),

  NON_EMPTY_FOLDER("nonEmptyFolder"),
  NON_EMPTY_CATEGORY("nonEmptyCategory"),
  USER_HOME_FOLDER("userHomeFolder"),
  SYSTEM_FOLDER("systemFolder"),
  TEMPLATE_REFERENCED_IN_INSTANCES("templateReferencedInInstances"),
  VALIDATION_ERROR("validationError"),
  CONTINUATION_EXPIRED("continuationExpired");

  // NONE has no value.
  private final @Nullable String value;

  CedarErrorReasonKey(@Nullable String value) {
    this.value = value;
  }

  @JsonValue
  public @Nullable String getValue() {
    return value;
  }

}
