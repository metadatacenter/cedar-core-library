package org.metadatacenter.server.security.model.permission;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.metadatacenter.server.security.model.permission.category.CategoryAuthority;
import org.metadatacenter.server.security.model.permission.category.CategoryRole;
import org.metadatacenter.server.security.model.permission.resource.ResourceAuthority;
import org.metadatacenter.server.security.model.permission.resource.ResourceRole;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A role requirement is met by the held role or any stronger one. Ownership meets every requirement,
 * because an owner holds what a manager holds. A missing role meets none, and no authority meets a
 * missing requirement.
 */
class RoleRequirementTest {

  @ParameterizedTest(name = "held={0}, required={1}")
  @CsvSource(value = {
      "VIEWER,VIEWER,true", "VIEWER,EDITOR,false", "VIEWER,MANAGER,false",
      "EDITOR,VIEWER,true", "EDITOR,EDITOR,true", "EDITOR,MANAGER,false",
      "MANAGER,VIEWER,true", "MANAGER,EDITOR,true", "MANAGER,MANAGER,true",
      "VIEWER,<null>,false", "MANAGER,<null>,false"
  }, nullValues = "<null>")
  void aResourceRoleIncludesItselfAndEveryWeakerRole(ResourceRole held, ResourceRole required,
                                                      boolean expected) {
    assertEquals(expected, held.includes(required));
  }

  @ParameterizedTest(name = "held={0}, required={1}")
  @CsvSource(value = {
      "VIEWER,VIEWER,true", "VIEWER,CLASSIFIER,false", "VIEWER,EDITOR,false", "VIEWER,MANAGER,false",
      "CLASSIFIER,VIEWER,true", "CLASSIFIER,CLASSIFIER,true", "CLASSIFIER,EDITOR,false",
      "CLASSIFIER,MANAGER,false",
      "EDITOR,VIEWER,true", "EDITOR,CLASSIFIER,true", "EDITOR,EDITOR,true", "EDITOR,MANAGER,false",
      "MANAGER,VIEWER,true", "MANAGER,CLASSIFIER,true", "MANAGER,EDITOR,true", "MANAGER,MANAGER,true",
      "VIEWER,<null>,false", "MANAGER,<null>,false"
  }, nullValues = "<null>")
  void aCategoryRoleIncludesItselfAndEveryWeakerRole(CategoryRole held, CategoryRole required,
                                                      boolean expected) {
    assertEquals(expected, held.includes(required));
  }

  @ParameterizedTest(name = "role={0}, owner={1}, required={2}")
  @CsvSource(value = {
      "VIEWER,false,VIEWER,true", "VIEWER,false,EDITOR,false",
      "EDITOR,false,EDITOR,true", "EDITOR,false,MANAGER,false",
      "MANAGER,false,MANAGER,true",
      "VIEWER,true,MANAGER,true", "<null>,true,MANAGER,true",
      "<null>,false,VIEWER,false",
      "MANAGER,false,<null>,false", "<null>,true,<null>,false"
  }, nullValues = "<null>")
  void aResourceAuthoritySatisfiesWhatItsRoleOrOwnershipIncludes(ResourceRole role, boolean owner,
                                                                  ResourceRole required, boolean expected) {
    assertEquals(expected, new ResourceAuthority(role, owner).satisfies(required));
  }

  @ParameterizedTest(name = "role={0}, owner={1}, required={2}")
  @CsvSource(value = {
      "VIEWER,false,VIEWER,true", "VIEWER,false,CLASSIFIER,false",
      "CLASSIFIER,false,CLASSIFIER,true", "CLASSIFIER,false,EDITOR,false",
      "EDITOR,false,MANAGER,false", "MANAGER,false,MANAGER,true",
      "VIEWER,true,MANAGER,true", "<null>,true,MANAGER,true",
      "<null>,false,VIEWER,false",
      "MANAGER,false,<null>,false", "<null>,true,<null>,false"
  }, nullValues = "<null>")
  void aCategoryAuthoritySatisfiesWhatItsRoleOrOwnershipIncludes(CategoryRole role, boolean owner,
                                                                  CategoryRole required, boolean expected) {
    assertEquals(expected, new CategoryAuthority(role, owner).satisfies(required));
  }
}
