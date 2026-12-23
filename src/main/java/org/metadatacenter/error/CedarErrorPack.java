package org.metadatacenter.error;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.jspecify.annotations.Nullable;
import org.metadatacenter.http.CedarResponseStatus;
import org.metadatacenter.operation.CedarOperationDescriptor;

import java.util.HashMap;
import java.util.Map;

public class CedarErrorPack {

  private CedarResponseStatus status = CedarResponseStatus.INTERNAL_SERVER_ERROR;
  private CedarErrorType errorType = CedarErrorType.NONE;

  /**
   * Whether {@link #status(CedarResponseStatus)} was called for this pack.
   *
   * <p>Needed because {@link #errorType(CedarErrorType)} derives the status from the type, and an
   * explicitly chosen status must win whichever order the two are called in. Several callers pick a
   * status and a type independently — {@code CedarAssertionResult} offers {@code forbidden()} and
   * {@code errorType()} as separate builder steps — so deriving unconditionally would silently turn a
   * deliberate 403 into the type's default.
   */
  private boolean statusChosenExplicitly = false;
  private @Nullable CedarErrorKey errorKey = CedarErrorKey.NONE;
  private CedarErrorReasonKey errorReasonKey = CedarErrorReasonKey.NONE;
  private @Nullable String message;
  private final Map<String, Object> parameters;
  private final Map<String, Object> objects;
  private final Map<String, Object> entities;
  // A security exception may pass no suggested action, which clears the default.
  private @Nullable CedarSuggestedAction suggestedAction = CedarSuggestedAction.NONE;
  private @Nullable Exception originalException;
  private @Nullable CedarErrorPackException sourceException;
  private @Nullable CedarOperationDescriptor operation;

  public CedarErrorPack() {
    parameters = new HashMap<>();
    entities = new HashMap<>();
    objects = new HashMap<>();
  }

  public CedarErrorPack(CedarErrorPack other) {
    this();
    if (other != null) {
      status = other.getStatus();
      // Carried over so a status the original chose is not later overwritten by a derive on the copy.
      statusChosenExplicitly = other.statusChosenExplicitly;
      errorType = other.getErrorType();
      errorKey = other.getErrorKey();
      errorReasonKey = other.getErrorReasonKey();
      message = other.getMessage();
      parameters.putAll(other.getParameters());
      objects.putAll(other.getObjects());
      entities.putAll(other.getEntities());
      suggestedAction = other.getSuggestedAction();
      originalException = other.getOriginalException();
      sourceException = other.getSourceException();
      operation = other.getOperation();
    }
  }

  /**
   * Takes what {@code other} set and keeps everything else. The status, the type, the keys and the
   * suggested action all start at a default rather than null, so the merge takes a status only when it
   * was chosen, and each of the others only when it differs from NONE. The type is applied through
   * {@link #errorType(CedarErrorType)}, so it supplies a status only where none was chosen.
   */
  public void merge(CedarErrorPack other) {
    if (other.statusChosenExplicitly) {
      status(other.getStatus());
    }
    if (other.errorType != null && other.errorType != CedarErrorType.NONE) {
      errorType(other.getErrorType());
    }
    if (other.errorKey != null && other.errorKey != CedarErrorKey.NONE) {
      errorKey = other.getErrorKey();
    }
    if (other.errorReasonKey != null && other.errorReasonKey != CedarErrorReasonKey.NONE) {
      errorReasonKey = other.getErrorReasonKey();
    }
    if (other.message != null) {
      message = other.getMessage();
    }
    if (!other.parameters.isEmpty()) {
      parameters.clear();
      parameters.putAll(other.getParameters());
    }
    if (!other.objects.isEmpty()) {
      objects.clear();
      objects.putAll(other.getObjects());
    }
    if (!other.entities.isEmpty()) {
      entities.clear();
      entities.putAll(other.getEntities());
    }
    if (other.suggestedAction != null && other.suggestedAction != CedarSuggestedAction.NONE) {
      suggestedAction = other.getSuggestedAction();
    }
    if (other.originalException != null) {
      originalException = other.getOriginalException();
    }
    if (other.sourceException != null) {
      sourceException = other.getSourceException();
    }
    if (other.operation != null) {
      operation = other.getOperation();
    }
  }

  public CedarResponseStatus getStatus() {
    return status;
  }

  /**
   * The numeric status, so a client does not have to map the enum name back to one.
   *
   * <p>{@link CedarResponseStatus} serializes as its constant name, so an exception-mapped failure
   * carried {@code "status": "NOT_FOUND"} and no number, while a refusal built through
   * {@code CedarResponse} carried {@code statusCode}. Reading one field worked against half the
   * failures in the system.
   */
  public int getStatusCode() {
    return status == null ? CedarResponseStatus.INTERNAL_SERVER_ERROR.getStatusCode() : status.getStatusCode();
  }

  public CedarErrorPack status(CedarResponseStatus status) {
    this.status = status;
    this.statusChosenExplicitly = true;
    return this;
  }

  /**
   * Whether anything decided this pack's status, either by choosing one or by recording an error
   * type that implies one.
   *
   * <p>The field initialiser is a fallback, not a decision: a pack nobody statused reports 500, and
   * that is how a client mistake gets reported as a server fault. The exception mapper asks this to
   * tell a deliberate 500 from one that merely fell through, since the two are indistinguishable by
   * the status alone.
   */
  public boolean hasResolvedStatus() {
    return statusChosenExplicitly || (errorType != null && errorType != CedarErrorType.NONE
        && errorType.getStatus() != null);
  }

  public CedarErrorType getErrorType() {
    return errorType;
  }

  /**
   * Records the kind of error, and adopts the status that kind implies unless one was chosen
   * explicitly.
   *
   * <p>The status used to default to 500 and stay there: {@link CedarErrorType} declares the right
   * status for each kind — {@code INVALID_ARGUMENT} is a 400 — but nothing consulted it except
   * {@code BackendCallError}. Every other place that built a pack with a type and no status reported a
   * client's mistake as a server fault, with the response body correctly describing itself as
   * {@code invalidArgument} beside a 500. Deriving here fixes those at the source rather than asking
   * every construction site to remember.
   *
   * <p>{@link CedarErrorType#NONE} maps to 200 and is the initial value, so it is deliberately not
   * derived from: adopting it would turn an error response into a success.
   */
  public CedarErrorPack errorType(CedarErrorType errorType) {
    this.errorType = errorType;
    if (!statusChosenExplicitly && errorType != null && errorType != CedarErrorType.NONE
        && errorType.getStatus() != null) {
      this.status = errorType.getStatus();
    }
    return this;
  }

  public @Nullable CedarErrorKey getErrorKey() {
    return errorKey;
  }

  public CedarErrorPack errorKey(@Nullable CedarErrorKey errorKey) {
    this.errorKey = errorKey;
    return this;
  }

  public CedarErrorReasonKey getErrorReasonKey() {
    return errorReasonKey;
  }

  public CedarErrorPack errorReasonKey(CedarErrorReasonKey errorReasonKey) {
    this.errorReasonKey = errorReasonKey;
    return this;
  }

  public @Nullable String getMessage() {
    return message;
  }

  public CedarErrorPack message(@Nullable String message) {
    this.message = message;
    return this;
  }

  public Map<String, Object> getParameters() {
    return parameters;
  }

  public Map<String, Object> getObjects() {
    return objects;
  }

  public Map<String, Object> getEntities() {
    return entities;
  }

  public CedarErrorPack parameter(String name, @Nullable Object value) {
    this.parameters.put(name, value);
    return this;
  }

  public CedarErrorPack object(String name, Object value) {
    this.objects.put(name, value);
    return this;
  }

  public CedarErrorPack entity(String name, Object value) {
    this.entities.put(name, value);
    return this;
  }

  public @Nullable CedarSuggestedAction getSuggestedAction() {
    return suggestedAction;
  }

  public CedarErrorPack suggestedAction(@Nullable CedarSuggestedAction suggestedAction) {
    this.suggestedAction = suggestedAction;
    return this;
  }

  public @Nullable CedarErrorPackException getSourceException() {
    return sourceException;
  }

  public CedarErrorPack sourceException(Exception sourceException) {
    this.originalException = sourceException;
    this.sourceException = new CedarErrorPackException(sourceException);
    return this;
  }

  @JsonIgnore
  public @Nullable Exception getOriginalException() {
    return originalException;
  }

  public void sourceException(CedarErrorPackException sourceException) {
    this.sourceException = sourceException;
  }

  public @Nullable CedarOperationDescriptor getOperation() {
    return operation;
  }

  public CedarErrorPack operation(CedarOperationDescriptor operation) {
    this.operation = operation;
    return this;
  }

  public void resetSourceException() {
    this.originalException = null;
    this.sourceException = null;
  }

}
