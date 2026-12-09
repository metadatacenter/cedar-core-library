package org.metadatacenter.exception.security;

import org.jspecify.annotations.Nullable;
import org.metadatacenter.error.CedarErrorKey;
import org.metadatacenter.error.CedarErrorType;
import org.metadatacenter.error.CedarSuggestedAction;
import org.metadatacenter.exception.CedarException;

public class CedarAccessException extends CedarException {

  public CedarAccessException(String message, CedarErrorKey errorKey, @Nullable CedarSuggestedAction suggestedAction,
      @Nullable Exception e) {
    super(message, e);
    errorPack.errorType(CedarErrorType.AUTHORIZATION);
    errorPack.errorKey(errorKey);
    errorPack.suggestedAction(suggestedAction);
  }

  public CedarAccessException(String message, CedarErrorKey errorKey, @Nullable CedarSuggestedAction suggestedAction) {
    this(message, errorKey, suggestedAction, null);
  }
}
