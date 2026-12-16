package org.metadatacenter.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.metadatacenter.id.CedarValueConstraintId;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * The import path localizes an artifact's {@code @id} under the prefix of the resource type its
 * {@code @type} names, and it descends only into children whose {@code @type} names one. A static field
 * is stored as a field, under the field prefix.
 */
class CedarResourceTypeTest {

  @Test
  void eachArtifactTypeIsFoundByItsAtType() {
    assertSame(CedarResourceType.FIELD, CedarResourceType.forAtType(CedarResourceType.AtType.FIELD));
    assertSame(CedarResourceType.ELEMENT, CedarResourceType.forAtType(CedarResourceType.AtType.ELEMENT));
    assertSame(CedarResourceType.TEMPLATE, CedarResourceType.forAtType(CedarResourceType.AtType.TEMPLATE));
    assertSame(CedarResourceType.VALUE_CONSTRAINT,
        CedarResourceType.forAtType(CedarResourceType.AtType.VALUE_CONSTRAINT));
  }

  @Test
  void aStaticFieldIsAField() {
    assertSame(CedarResourceType.FIELD, CedarResourceType.forAtType(CedarResourceType.AtType.STATIC_FIELD));
  }

  @Test
  void anAtTypeThatNamesNoArtifactFindsNoType() {
    assertNull(CedarResourceType.forAtType("https://schema.metadatacenter.org/core/TemplateInstance"));
    assertNull(CedarResourceType.forAtType(null));
  }

  /**
   * The wire names of a value constraint are stored data and part of the shared contract: the resource
   * and YAML type, the collection and URI path, and the JSON-LD type.
   */
  @Test
  void aValueConstraintHasTheContractNames() {
    CedarResourceType type = CedarResourceType.VALUE_CONSTRAINT;

    assertEquals("value-constraint", type.getValue());
    assertEquals("value-constraints", type.getPrefix());
    assertEquals("https://schema.metadatacenter.org/core/ValueConstraint", type.getAtType());
    assertEquals(CedarValueConstraintId.class, type.getResourceIdClass());
    assertSame(type, CedarResourceType.forValue("value-constraint"));
    assertSame(type, CedarResourceType.forPrefix("value-constraints"));
    assertSame(type, CedarResourceType.forResourceIdClass(CedarValueConstraintId.class));
  }

  /** The experimental spellings the contract rejects name no type. */
  @Test
  void rejectedAliasesOfAValueConstraintFindNoType() {
    for (String alias : Set.of("value-domain", "valueDomain", "valueConstraint", "value_constraint",
        "ValueConstraint", "value-constraints")) {
      assertNull(CedarResourceType.forValue(alias), alias);
    }
    for (String alias : Set.of("value-domains", "valueConstraints", "value-constraint")) {
      assertNull(CedarResourceType.forPrefix(alias), alias);
    }
    assertNull(CedarResourceType.forAtType("https://schema.metadatacenter.org/core/ValueDomain"));
    assertNull(CedarResourceType.forAtType("ValueConstraint"));
  }

  /** Adding the type appended it, so no existing constant moved. */
  @Test
  void existingTypesKeepTheirOrdinals() {
    CedarResourceType[] types = CedarResourceType.values();
    String[] before = {"FOLDER", "FIELD", "ELEMENT", "TEMPLATE", "ELEMENT_INSTANCE", "INSTANCE", "USER", "GROUP",
        "CATEGORY", "MESSAGE", "USERMESSAGE", "PROCESS"};
    for (int i = 0; i < before.length; i++) {
      assertEquals(before[i], types[i].name());
    }
    assertEquals(CedarResourceType.VALUE_CONSTRAINT, types[types.length - 1]);
  }

  /**
   * Fields, elements, templates and value constraints have versions. The version commands demand the
   * update permission of a versioned type and refuse every other type.
   */
  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void onlySchemaArtifactsAreVersioned(CedarResourceType type) {
    Set<CedarResourceType> versioned = Set.of(CedarResourceType.FIELD, CedarResourceType.ELEMENT,
        CedarResourceType.TEMPLATE, CedarResourceType.VALUE_CONSTRAINT);

    assertEquals(versioned.contains(type), type.isVersioned());
  }

  /** A DOI can be minted for a template or a template instance and for nothing else. */
  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void onlyTemplatesAndInstancesSupportADoi(CedarResourceType type) {
    Set<CedarResourceType> withDoi = Set.of(CedarResourceType.TEMPLATE, CedarResourceType.INSTANCE);

    assertEquals(withDoi.contains(type), type.supportsDOI());
  }

  @Test
  void aValueConstraintSupportsNoDoi() {
    assertFalse(CedarResourceType.VALUE_CONSTRAINT.supportsDOI());
  }

  /** Only fields and elements can be children of a template or an element. A field refers to a value constraint. */
  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void onlyFieldsAndElementsCanBeSchemaArtifactChildren(CedarResourceType type) {
    Set<CedarResourceType> children = Set.of(CedarResourceType.FIELD, CedarResourceType.ELEMENT);

    assertEquals(children.contains(type), type.canBeSchemaArtifactChild());
  }

  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void eachTypeIsFoundByItsValueAndByItsPrefix(CedarResourceType type) {
    assertSame(type, CedarResourceType.forValue(type.getValue()));
    assertSame(type, CedarResourceType.forPrefix(type.getPrefix()));
  }

  /** Two types never share a value, a prefix or an {@code @type}, so every reverse lookup is unambiguous. */
  @Test
  void valuesPrefixesAndAtTypesAreDistinct() {
    CedarResourceType[] types = CedarResourceType.values();
    for (CedarResourceType first : types) {
      for (CedarResourceType second : types) {
        if (first == second) {
          continue;
        }
        assertFalse(first.getValue().equals(second.getValue()), first + " and " + second);
        assertFalse(first.getPrefix().equals(second.getPrefix()), first + " and " + second);
        if (first.getAtType() != null) {
          assertFalse(first.getAtType().equals(second.getAtType()), first + " and " + second);
        }
      }
    }
  }

  @Test
  void aValueOrPrefixThatNamesNoTypeFindsNoType() {
    assertNull(CedarResourceType.forValue("artifact"));
    assertNull(CedarResourceType.forValue(null));
    assertNull(CedarResourceType.forPrefix("artifacts"));
  }
}
