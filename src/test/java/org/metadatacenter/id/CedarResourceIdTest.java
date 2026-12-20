package org.metadatacenter.id;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.metadatacenter.model.CedarResourceType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The servers turn an identifier string and a resource type into a typed identifier through these
 * builders, and the graph reader goes the other way, from an identifier class back to its type. A
 * builder that answers with the wrong class fails a cast far from the cause.
 */
class CedarResourceIdTest {

  private static final String ID = "https://repo.example.org/any/0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f";

  private static final Set<CedarResourceType> FILESYSTEM = Set.of(CedarResourceType.FOLDER,
      CedarResourceType.FIELD, CedarResourceType.ELEMENT, CedarResourceType.TEMPLATE, CedarResourceType.INSTANCE,
      CedarResourceType.VALUE_CONSTRAINT);
  private static final Set<CedarResourceType> ARTIFACTS = Set.of(CedarResourceType.FIELD,
      CedarResourceType.ELEMENT, CedarResourceType.TEMPLATE, CedarResourceType.INSTANCE,
      CedarResourceType.VALUE_CONSTRAINT);
  private static final Set<CedarResourceType> SCHEMA_ARTIFACTS = Set.of(CedarResourceType.FIELD,
      CedarResourceType.ELEMENT, CedarResourceType.TEMPLATE, CedarResourceType.VALUE_CONSTRAINT);

  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void eachTypeBuildsItsOwnIdentifierClassAndThatClassLeadsBackToTheType(CedarResourceType type) {
    Class<CedarResourceId> idClass = type.getResourceIdClass();
    CedarResourceId id = CedarResourceId.build(ID, type);

    if (idClass == null) {
      assertNull(id, "a type without an identifier class builds nothing");
      return;
    }
    assertEquals(idClass, id.getClass());
    assertEquals(ID, id.getId());
    assertSame(type, CedarResourceType.forResourceIdClass(idClass));
  }

  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void eachNarrowerBuilderAnswersOnlyForTheTypesItHolds(CedarResourceType type) {
    assertBuilds(FILESYSTEM.contains(type), type, CedarFilesystemResourceId.build(ID, type));
    assertBuilds(ARTIFACTS.contains(type), type, CedarArtifactId.build(ID, type));
    assertBuilds(SCHEMA_ARTIFACTS.contains(type), type, CedarSchemaArtifactId.build(ID, type));
    assertBuilds(type == CedarResourceType.INSTANCE, type, CedarInstanceArtifactId.build(ID, type));
  }

  private static void assertBuilds(boolean expected, CedarResourceType type, CedarResourceId built) {
    if (expected) {
      assertNotNull(built, type.getValue());
      assertEquals(type.getResourceIdClass(), built.getClass(), type.getValue());
      assertEquals(ID, built.getId());
    } else {
      assertNull(built, type.getValue());
    }
  }

  /**
   * The bridge reads an artifact's type from its IRI before it mints a DOI, and the monitor accepts
   * its input as a complete identity only when the parts print back to exactly that input.
   */
  @ParameterizedTest
  @CsvSource({
      "https://repo.metadatacenter.org/templates/0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f,https,repo.metadatacenter.org,TEMPLATE",
      "https://repo.metadatacenter.org/template-elements/0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f,https,repo.metadatacenter.org,ELEMENT",
      "https://repo.metadatacenter.org/template-fields/0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f,https,repo.metadatacenter.org,FIELD",
      "https://repo.metadatacenter.org/template-instances/0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f,https,repo.metadatacenter.org,INSTANCE",
      "https://repo.metadatacenter.org/value-constraints/0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f,https,repo.metadatacenter.org,VALUE_CONSTRAINT",
      "https://repo.metadatacenter.orgx/folders/0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f,https,repo.metadatacenter.orgx,FOLDER",
      "http://metadatacenter.org/users/0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f,http,metadatacenter.org,USER"})
  void aCedarIriSplitsIntoItsPartsAndPrintsBackUnchanged(String iri, String protocol, String serverName,
                                                         CedarResourceType type) {
    CedarFQResourceId id = CedarFQResourceId.build(iri);

    assertEquals(protocol, id.getProtocol());
    assertEquals(serverName, id.getServerName());
    assertSame(type, id.getType());
    assertEquals("0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f", id.getUuid());
    assertEquals(iri, id.toString());
  }

  @Test
  void textThatIsNotACedarIriBuildsNoIdentifier() {
    assertNull(CedarFQResourceId.build("https://repo.metadatacenter.org/things/0f5a3b0e"),
        "a collection that names no resource type");
    assertNull(CedarFQResourceId.build("https://repo.metadatacenter.org/templates/0f5a3b0e/"),
        "a trailing slash shifts the segments, so the uuid is read as the collection");
    assertNull(CedarFQResourceId.build("0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f"));
    assertNull(CedarFQResourceId.build(""));
  }

  @Test
  void anUppercaseUuidIsReadWholeAndKeepsItsSpelling() {
    String iri = "https://repo.metadatacenter.org/templates/0F5A3B0E-6F1A-4D1B-9C2E-1A2B3C4D5E6F";

    CedarFQResourceId id = CedarFQResourceId.build(iri);

    assertSame(CedarResourceType.TEMPLATE, id.getType());
    assertEquals("0F5A3B0E-6F1A-4D1B-9C2E-1A2B3C4D5E6F", id.getUuid());
    assertEquals(iri, id.toString());
  }

  /**
   * A field's IRI never reads as a value constraint, and the reverse. A binding that names a field
   * where a value constraint is expected is refused on the type the IRI carries.
   */
  @Test
  void aFieldIriAndAValueConstraintIriKeepTheirOwnTypes() {
    String uuid = "10000000-0000-4000-8000-000000000001";

    CedarFQResourceId field = CedarFQResourceId.build("https://repo.metadatacenter.org/template-fields/" + uuid);
    CedarFQResourceId constraint = CedarFQResourceId.build("https://repo.metadatacenter.org/value-constraints/" + uuid);

    assertSame(CedarResourceType.FIELD, field.getType());
    assertSame(CedarResourceType.VALUE_CONSTRAINT, constraint.getType());
    assertNull(CedarFQResourceId.build("https://repo.metadatacenter.org/value-domains/" + uuid),
        "an experimental collection name is not a value-constraint collection");
    assertNull(CedarFQResourceId.build("https://repo.metadatacenter.org/valueConstraints/" + uuid));
  }

  /**
   * A value constraint's identifier is a schema-artifact identifier and never a field identifier, so a
   * field-only code path cannot accept one by a cast.
   */
  @Test
  void aValueConstraintIdentifierIsASchemaArtifactIdentifierAndNotAFieldIdentifier() {
    CedarResourceId id = CedarResourceId.build(ID, CedarResourceType.VALUE_CONSTRAINT);

    assertTrue(id instanceof CedarValueConstraintId);
    assertTrue(id instanceof CedarSchemaArtifactId);
    assertTrue(id instanceof CedarArtifactId);
    assertFalse(id instanceof CedarFieldId);
    assertFalse(id instanceof CedarInstanceArtifactId);
    assertNull(CedarInstanceArtifactId.build(ID, CedarResourceType.VALUE_CONSTRAINT));
    assertSame(id, ((CedarFilesystemResourceId) id).asArtifactId());
    assertEquals(CedarValueConstraintId.build(ID), CedarFieldId.build(ID),
        "identifiers compare by IRI, so the type is checked separately from equality");
  }

  /**
   * An identifier is its IRI, whatever class carries it: a caller that builds an untyped identifier
   * and one that builds a typed identifier for the same resource hold equal identifiers. Equality is
   * symmetric and agrees with the hash code, so a set or map treats every class alike. A user's IRI
   * once compared only with other user identifiers, in one direction.
   */
  @Test
  void identifiersAreEqualByTheirIriWhateverTheirClass() {
    List<CedarResourceId> sameIri = List.of(CedarUserId.build(ID), CedarGroupId.build(ID),
        CedarCategoryId.build(ID), CedarFolderId.build(ID), CedarTemplateId.build(ID),
        CedarUntypedSchemaArtifactId.build(ID), CedarUntypedFilesystemResourceId.build(ID));
    for (CedarResourceId first : sameIri) {
      for (CedarResourceId second : sameIri) {
        String pair = first.getClass().getSimpleName() + " against " + second.getClass().getSimpleName();
        assertEquals(first, second, pair);
        assertEquals(first.hashCode(), second.hashCode(), pair);
      }
    }
    assertEquals(1, new HashSet<>(sameIri).size());
  }

  @Test
  void identifiersOfOneTypeAreEqualByTheirText() {
    assertEquals(CedarGroupId.build(ID), CedarGroupId.build(ID));
    assertEquals(CedarGroupId.build(ID).hashCode(), CedarGroupId.build(ID).hashCode());
    assertEquals(CedarUserId.build(ID), CedarUserId.build(ID));
    assertNotEquals(CedarUserId.build(ID), CedarUserId.build(ID + "x"));
  }

  /** A log line or message that names a resource prints the resource's identifier. */
  @ParameterizedTest
  @EnumSource(value = CedarResourceType.class, names = {"FOLDER", "FIELD", "ELEMENT", "TEMPLATE", "INSTANCE",
      "CATEGORY", "GROUP", "USER", "VALUE_CONSTRAINT"})
  void anIdentifierPrintsAsItsIri(CedarResourceType type) {
    String iri = "https://repo.metadatacenter.org/" + type.getPrefix() + "/4c4d8fc5-6c59-4e02-94f4-edb0bce84d9a";
    CedarResourceId id = CedarResourceId.build(iri, type);
    assertEquals(iri, id.toString());
    assertEquals("deleting " + iri, "deleting " + id);
  }

  @Test
  void anIdentifierIsNeverEqualToItsText() {
    assertFalse(CedarUserId.build(ID).equals(ID));
    assertFalse(CedarUserId.build(ID).equals(null));
    assertNotEquals(CedarUserId.build(ID).hashCode(), CedarUserId.build(ID + "x").hashCode());
  }

  @Test
  void theRemainingBuildersKeepTheIdentifierTheyAreGiven() {
    assertEquals(ID, CedarUntypedResourceId.build(ID).getId());
    assertEquals(ID, CedarUntypedArtifactId.build(ID).getId());
    assertEquals(ID, CedarElementInstanceId.build(ID).getId());
    CedarTypedSchemaArtifactId typed = CedarTypedSchemaArtifactId.build(CedarResourceType.ELEMENT, ID);
    assertEquals(ID, typed.getId());
    assertSame(CedarResourceType.ELEMENT, typed.getType());
  }

  @Test
  void aFilesystemIdentifierNarrowsToItself() {
    CedarFilesystemResourceId folder = CedarFolderId.build(ID);
    CedarFilesystemResourceId template = CedarTemplateId.build(ID);

    assertSame(folder, folder.asFolderId());
    assertSame(template, template.asArtifactId());
  }
}
