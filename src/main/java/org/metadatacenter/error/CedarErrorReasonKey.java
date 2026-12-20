package org.metadatacenter.error;

import org.jspecify.annotations.Nullable;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CedarErrorReasonKey {

  NONE(null),

  // Standalone definitions and schema bindings. Preserve the library diagnostic codes on the wire.
  ALREADY_PUBLISHED("alreadyPublished"),
  AMBIGUOUS_BINDING("ambiguous-binding"),
  BINDING_AMBIGUOUS("bindingAmbiguous"),
  BINDING_DATATYPE_MISMATCH("bindingDatatypeMismatch"),
  BINDING_DEPENDENCY_LIMIT("bindingDependencyLimit"),
  BINDING_DEPTH_EXCEEDED("bindingDepthExceeded"),
  BINDING_DETACHED("bindingDetached"),
  BINDING_IDENTITY_MISMATCH("bindingIdentityMismatch"),
  BINDING_SNAPSHOT_MISMATCH("bindingSnapshotMismatch"),
  BINDING_SOURCE_MISSING("bindingSourceMissing"),
  BINDING_SOURCE_NOT_PUBLISHED("bindingSourceNotPublished"),
  BINDING_SOURCE_UNAVAILABLE("bindingSourceUnavailable"),
  BINDING_VERIFICATION_UNAVAILABLE("bindingVerificationUnavailable"),
  BINDING_VERSION_MISMATCH("bindingVersionMismatch"),
  BINDING_WRITES_DISABLED("bindingWritesDisabled"),
  COMPACT_BODY("compactBody"),
  COMPACT_NEEDS_YAML("compactNeedsYaml"),
  COMPOSITION_DISABLED("compositionDisabled"),
  DEFINITION_WRITES_DISABLED("definitionWritesDisabled"),
  DEPENDENCY_LIMIT("dependency-limit"),
  DEPENDENCY_UNAVAILABLE("dependency-unavailable"),
  DETACHED_BINDING("detached-binding"),
  DRAFT_REQUIRED("draftRequired"),
  EMPTY_BODY("emptyBody"),
  EXISTING_CONTENT_CHANGED("existingContentChanged"),
  FORBIDDEN_DEFINITION_KEY("forbidden-definition-key"),
  INCOMPATIBLE_DATATYPE("incompatible-datatype"),
  INVALID_RULE("invalid-rule"),
  INVALID_COPY("invalidCopy"),
  INVALID_COPY_SOURCE("invalidCopySource"),
  INVALID_VERSION("invalidVersion"),
  JSON_BODY_REQUIRED("jsonBodyRequired"),
  LIFECYCLE_CHANGE_REFUSED("lifecycleChangeRefused"),
  LIFECYCLE_LINK_CHANGED("lifecycleLinkChanged"),
  LIFECYCLE_LINK_REFUSED("lifecycleLinkRefused"),
  LIFECYCLE_UNAVAILABLE("lifecycleUnavailable"),
  MALFORMED_REFERENCE("malformed-reference"),
  MALFORMED_SNAPSHOT("malformed-snapshot"),
  MALFORMED_JSON("malformedJson"),
  MALFORMED_YAML("malformedYaml"),
  MISSING_DATATYPE("missing-datatype"),
  MIXED_INLINE_AND_BOUND("mixed-inline-and-bound"),
  MODEL_VERSION_CONFLICT("model-version-conflict"),
  MODEL_SUPPORT_UNAVAILABLE("modelSupportUnavailable"),
  NEW_DRAFT_VERSION_REQUIRED("newDraftVersionRequired"),
  NO_RDF_FORM("noRdfForm"),
  NOT_PUBLISHED("not-published"),
  NOT_A_FROZEN_PUBLICATION("notAFrozenPublication"),
  PREDECESSOR_INVALID("predecessorInvalid"),
  PREDECESSOR_NOT_FOUND("predecessorNotFound"),
  PREDECESSOR_NOT_PUBLISHED("predecessorNotPublished"),
  PREDECESSOR_REQUIRED("predecessorRequired"),
  PUBLICATION_REFUSED("publicationRefused"),
  PUBLISHED_STATUS_REQUIRED("publishedStatusRequired"),
  REFERENCE_CHECK_UNAVAILABLE("referenceCheckUnavailable"),
  REFERENCE_OPERAND_COPY_UNAVAILABLE("referenceOperandCopyUnavailable"),
  REJECTED_ALIAS("rejected-alias"),
  ROUND_TRIP_FAILED("roundTripFailed"),
  SNAPSHOT_MISMATCH("snapshot-mismatch"),
  SUCCESSOR_EXISTS("successorExists"),
  SUCCESSOR_VERSION_REQUIRED("successorVersionRequired"),
  TRUSTED_SERVICE_REQUIRED("trustedServiceRequired"),
  UNEXPECTED_TRANSITION("unexpectedTransition"),
  UNIDENTIFIED_BOUND_SCHEMA("unidentifiedBoundSchema"),
  UNKNOWN_KEY("unknown-key"),
  UNPINNED_TERMINOLOGY("unpinnedTerminology"),
  UNREADABLE_YAML("unreadableYaml"),
  UNRESOLVED_REFERENCE("unresolved-reference"),
  UNSUPPORTED_DATATYPE("unsupported-datatype"),
  UNSUPPORTED_FIELD_TYPE("unsupported-field-type"),
  UNSUPPORTED_OPERATOR("unsupported-operator"),
  VALUE_CONSTRAINT_BINDING("valueConstraintBinding"),
  VERSION_MISMATCH("version-mismatch"),
  VERSION_BELOW_DRAFT("versionBelowDraft"),
  VERSION_NOT_ABOVE_PREDECESSOR("versionNotAbovePredecessor"),
  WRONG_REFERENCE_KIND("wrong-reference-kind"),
  YAML_CONVERSION_UNSUPPORTED("yamlConversionUnsupported"),

  NON_EMPTY_FOLDER("nonEmptyFolder"),
  NON_EMPTY_CATEGORY("nonEmptyCategory"),
  USER_HOME_FOLDER("userHomeFolder"),
  SYSTEM_FOLDER("systemFolder"),
  TEMPLATE_REFERENCED_IN_INSTANCES("templateReferencedInInstances"),
  VALIDATION_ERROR("validationError"),
  CONTINUATION_EXPIRED("continuationExpired");

  /** Map diagnostics supplied by the artifact and validation libraries without exposing arbitrary text. */
  public static CedarErrorReasonKey fromCode(@Nullable String code) {
    if ("unsupportedOperator".equals(code)) return UNSUPPORTED_OPERATOR;
    for (var reason : values()) {
      if (code != null && code.equals(reason.value)) return reason;
    }
    return VALIDATION_ERROR;
  }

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
