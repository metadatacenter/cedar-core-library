package org.metadatacenter.id;

/**
 * The identity of one revision of a standalone value constraint. A value constraint is a versioned
 * schema artifact, so its identifier belongs to that family. It is never a field identifier: a field
 * refers to a value constraint by this identity and an exact version, and does not contain it.
 */
public class CedarValueConstraintId extends CedarSchemaArtifactId {

  private CedarValueConstraintId() {
  }

  protected CedarValueConstraintId(String id) {
    super(id);
  }

  public static CedarValueConstraintId build(String id) {
    return new CedarValueConstraintId(id);
  }
}
