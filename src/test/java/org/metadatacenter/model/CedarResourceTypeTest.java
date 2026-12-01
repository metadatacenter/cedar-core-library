package org.metadatacenter.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
   * Only fields, elements and templates have versions. The version commands demand the update
   * permission of a versioned type and refuse every other type.
   */
  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void onlyFieldsElementsAndTemplatesAreVersioned(CedarResourceType type) {
    Set<CedarResourceType> versioned = Set.of(
        CedarResourceType.FIELD, CedarResourceType.ELEMENT, CedarResourceType.TEMPLATE);

    assertEquals(versioned.contains(type), type.isVersioned());
  }

  /** A DOI can be minted for a template or a template instance and for nothing else. */
  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void onlyTemplatesAndInstancesSupportADoi(CedarResourceType type) {
    Set<CedarResourceType> withDoi = Set.of(CedarResourceType.TEMPLATE, CedarResourceType.INSTANCE);

    assertEquals(withDoi.contains(type), type.supportsDOI());
  }

  @ParameterizedTest
  @EnumSource(CedarResourceType.class)
  void eachTypeIsFoundByItsValueAndByItsPrefix(CedarResourceType type) {
    assertSame(type, CedarResourceType.forValue(type.getValue()));
    assertSame(type, CedarResourceType.forPrefix(type.getPrefix()));
  }

  @Test
  void aValueOrPrefixThatNamesNoTypeFindsNoType() {
    assertNull(CedarResourceType.forValue("artifact"));
    assertNull(CedarResourceType.forValue(null));
    assertNull(CedarResourceType.forPrefix("artifacts"));
  }
}
