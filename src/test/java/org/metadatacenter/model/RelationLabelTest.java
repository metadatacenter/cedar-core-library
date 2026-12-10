package org.metadatacenter.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.metadatacenter.server.security.model.permission.category.CategoryRole;
import org.metadatacenter.server.security.model.permission.resource.ResourceRole;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Grants live in the graph as relationships, and the relationship's type is the only record of the
 * role. The workspace library reads a resource grant's role through these labels and writes a category
 * grant under the label its category role selects, so the names are stored data. A changed mapping
 * hides every existing grant of that role.
 */
class RelationLabelTest {

  /**
   * Resource grants are stored and read under VIEWER_ROLE, EDITOR_ROLE and MANAGER_ROLE.
   */
  @ParameterizedTest
  @CsvSource({
      "VIEWER_ROLE,VIEWER",
      "EDITOR_ROLE,EDITOR",
      "MANAGER_ROLE,MANAGER"})
  void eachStoredResourceGrantReadsBackAsItsRole(String storedRelation, ResourceRole role) {
    assertSame(role, RelationLabel.forValue(storedRelation).getResourceRole());
  }

  /** New resource grants are written under the canonical relationship labels. */
  @ParameterizedTest
  @CsvSource({"VIEWER,VIEWER_ROLE", "EDITOR,EDITOR_ROLE", "MANAGER,MANAGER_ROLE"})
  void eachResourceRoleIsWrittenUnderItsCanonicalRelation(ResourceRole role, String storedRelation) {
    RelationLabel written = RelationLabel.forResourceRole(role);

    assertEquals(storedRelation, written.toString());
    assertSame(role, RelationLabel.forValue(storedRelation).getResourceRole());
  }

  @Test
  void noResourceRoleSelectsNoRelation() {
    assertNull(RelationLabel.forResourceRole(null));
  }

  /** The resource ACL reader refuses a relation without a resource role rather than guessing one. */
  @ParameterizedTest
  @EnumSource(value = RelationLabel.class, mode = EnumSource.Mode.EXCLUDE,
      names = {"VIEWER_ROLE", "EDITOR_ROLE", "MANAGER_ROLE"})
  void everyOtherRelationCarriesNoResourceRole(RelationLabel label) {
    assertNull(label.getResourceRole(), label.getValue());
  }

  /**
   * Category grants are stored and read under VIEWER_ROLE, CLASSIFIER_ROLE, EDITOR_ROLE and MANAGER_ROLE.
   */
  @ParameterizedTest
  @CsvSource({
      "VIEWER_ROLE,VIEWER",
      "CLASSIFIER_ROLE,CLASSIFIER",
      "EDITOR_ROLE,EDITOR",
      "MANAGER_ROLE,MANAGER"})
  void eachStoredCategoryGrantReadsBackAsItsRole(String storedRelation, CategoryRole role) {
    assertSame(role, RelationLabel.forValue(storedRelation).getCategoryRole());
  }

  /** New category grants are written under the canonical relationship labels. */
  @ParameterizedTest
  @CsvSource({
      "VIEWER,VIEWER_ROLE", "CLASSIFIER,CLASSIFIER_ROLE",
      "EDITOR,EDITOR_ROLE", "MANAGER,MANAGER_ROLE"})
  void eachCategoryRoleIsWrittenUnderTheRelationItIsReadBackFrom(CategoryRole role, String storedRelation) {
    RelationLabel written = RelationLabel.forCategoryRole(role);

    assertEquals(storedRelation, written.toString());
    assertSame(role, RelationLabel.forValue(storedRelation).getCategoryRole());
  }

  /** The category ACL reader refuses a relation without a category role rather than guessing one. */
  @ParameterizedTest
  @EnumSource(value = RelationLabel.class, mode = EnumSource.Mode.EXCLUDE,
      names = {"VIEWER_ROLE", "CLASSIFIER_ROLE", "EDITOR_ROLE", "MANAGER_ROLE"})
  void everyOtherRelationCarriesNoCategoryRole(RelationLabel label) {
    assertNull(label.getCategoryRole(), label.getValue());
  }

  @Test
  void noCategoryRoleSelectsNoRelation() {
    assertNull(RelationLabel.forCategoryRole(null));
  }

  /** The Cypher builders splice {@code toString()} in as the relationship type. */
  @ParameterizedTest
  @EnumSource(RelationLabel.class)
  void everyLabelIsFoundByTheNameItWritesIntoAQuery(RelationLabel label) {
    assertSame(label, RelationLabel.forValue(label.toString()));
  }

  /** Relationship types are case-sensitive in the graph, so the lookup is too. */
  @Test
  void anUnknownRelationNameFindsNoLabel() {
    assertNull(RelationLabel.forValue("CANREAD"));
    assertNull(RelationLabel.forValue("CANWRITE"));
    assertNull(RelationLabel.forValue("CANATTACHCATEGORY"));
    assertNull(RelationLabel.forValue("CANWRITECATEGORY"));
    assertNull(RelationLabel.forValue("viewer_role"));
    assertNull(RelationLabel.forValue("READS"));
    assertNull(RelationLabel.forValue(""));
    assertNull(RelationLabel.forValue(null));
  }
}
