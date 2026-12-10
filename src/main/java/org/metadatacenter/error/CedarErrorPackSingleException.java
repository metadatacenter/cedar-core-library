package org.metadatacenter.error;

import org.jspecify.annotations.Nullable;

public class CedarErrorPackSingleException {

  // A Throwable's message is optional, and a pack built from no exception carries none of the three.
  protected StackTraceElement @Nullable [] stackTrace;
  protected @Nullable String message;
  protected @Nullable String localizedMessage;

  public StackTraceElement @Nullable [] getStackTrace() {
    return stackTrace;
  }

  public @Nullable String getMessage() {
    return message;
  }

  public @Nullable String getLocalizedMessage() {
    return localizedMessage;
  }

}
