package org.metadatacenter.server.security.model.permission;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.metadatacenter.id.CedarGroupId;
import org.metadatacenter.id.CedarUserId;
import org.metadatacenter.server.security.model.permission.category.CategoryPermissionGroup;
import org.metadatacenter.server.security.model.permission.category.CategoryPermissionGroupPermissionPair;
import org.metadatacenter.server.security.model.permission.category.CategoryPermissionUser;
import org.metadatacenter.server.security.model.permission.category.CategoryPermissionUserPermissionPair;
import org.metadatacenter.server.security.model.permission.category.CategoryRole;
import org.metadatacenter.server.security.model.permission.resource.ResourcePermissionGroup;
import org.metadatacenter.server.security.model.permission.resource.ResourcePermissionGroupPermissionPair;
import org.metadatacenter.server.security.model.permission.resource.ResourcePermissionUser;
import org.metadatacenter.server.security.model.permission.resource.ResourcePermissionUserPermissionPair;
import org.metadatacenter.server.security.model.permission.resource.ResourceRole;

import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A grant in a permission request identifies a user or a group by identifier and gives it one role.
 * Two grants are the same grant exactly when they identify the same principal of the same kind and
 * give it the same role. A user and a group are never the same principal, even when their
 * identifiers are equal, and a request for a resource never matches one for a category.
 */
class GrantIdentityTest {

  private static final String FIRST = "https://repo.example/users/first";
  private static final String SECOND = "https://repo.example/users/second";

  static Stream<Arguments> principals() {
    return Stream.of(
        Arguments.of("resource user", (Function<String, Object>) ResourcePermissionUser::new),
        Arguments.of("resource group", (Function<String, Object>) ResourcePermissionGroup::new),
        Arguments.of("category user", (Function<String, Object>) CategoryPermissionUser::new),
        Arguments.of("category group", (Function<String, Object>) CategoryPermissionGroup::new));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("principals")
  void aPrincipalIsIdentifiedByItsIdentifierAlone(String kind, Function<String, Object> principal) {
    Object first = principal.apply(FIRST);

    assertEquals(first, first);
    assertEquals(first, principal.apply(FIRST));
    assertEquals(first.hashCode(), principal.apply(FIRST).hashCode());
    assertNotEquals(first, principal.apply(SECOND));
    assertNotEquals(first, principal.apply(null));
    assertNotEquals(principal.apply(null), first);
    assertEquals(principal.apply(null), principal.apply(null));
    assertEquals(principal.apply(null).hashCode(), principal.apply(null).hashCode());
    assertFalse(first.equals(null));
    assertFalse(first.equals(FIRST));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("principals")
  void distinctPrincipalsSpreadAcrossHashes(String kind, Function<String, Object> principal) {
    Set<Integer> hashes = Stream.of(FIRST, SECOND, "https://repo.example/groups/third")
        .map(principal).map(Object::hashCode).collect(Collectors.toSet());

    assertTrue(hashes.size() > 1, kind);
  }

  @Test
  void aUserAndAGroupWithOneIdentifierAreDifferentPrincipals() {
    assertNotEquals(new ResourcePermissionUser(FIRST), new ResourcePermissionGroup(FIRST));
    assertNotEquals(new CategoryPermissionUser(FIRST), new CategoryPermissionGroup(FIRST));
    assertNotEquals(new ResourcePermissionUser(FIRST), new CategoryPermissionUser(FIRST));
  }

  @Test
  void resourceGrantsAreTheSameGrantOnlyForTheSamePrincipalAndRole() {
    assertGrantIdentity(
        (id, role) -> new ResourcePermissionUserPermissionPair(
            id == null ? null : new ResourcePermissionUser(id), role),
        List.of(ResourceRole.VIEWER, ResourceRole.MANAGER));
    assertGrantIdentity(
        (id, role) -> new ResourcePermissionGroupPermissionPair(
            id == null ? null : new ResourcePermissionGroup(id), role),
        List.of(ResourceRole.VIEWER, ResourceRole.MANAGER));
  }

  @Test
  void categoryGrantsAreTheSameGrantOnlyForTheSamePrincipalAndRole() {
    assertGrantIdentity(
        (id, role) -> new CategoryPermissionUserPermissionPair(
            id == null ? null : new CategoryPermissionUser(id), role),
        List.of(CategoryRole.CLASSIFIER, CategoryRole.MANAGER));
    assertGrantIdentity(
        (id, role) -> new CategoryPermissionGroupPermissionPair(
            id == null ? null : new CategoryPermissionGroup(id), role),
        List.of(CategoryRole.CLASSIFIER, CategoryRole.MANAGER));
  }

  @Test
  void eachPrincipalConvertsToAnIdentifierOfItsOwnKind() {
    assertInstanceOf(CedarUserId.class, new ResourcePermissionUser(FIRST).getResourceIds());
    assertEquals(FIRST, new ResourcePermissionUser(FIRST).getResourceIds().getId());
    assertInstanceOf(CedarGroupId.class, new ResourcePermissionGroup(FIRST).getResourceId());
    assertEquals(FIRST, new ResourcePermissionGroup(FIRST).getResourceId().getId());
    assertInstanceOf(CedarUserId.class, new CategoryPermissionUser(FIRST).getResourceId());
    assertEquals(FIRST, new CategoryPermissionUser(FIRST).getResourceId().getId());
    assertInstanceOf(CedarGroupId.class, new CategoryPermissionGroup(FIRST).getResourceId());
    assertEquals(FIRST, new CategoryPermissionGroup(FIRST).getResourceId().getId());
  }

  private static <R> void assertGrantIdentity(BiFunction<String, R, Object> grant, List<R> roles) {
    R role = roles.get(0);
    R otherRole = roles.get(1);
    Object first = grant.apply(FIRST, role);

    assertEquals(first, first);
    assertEquals(first, grant.apply(FIRST, role));
    assertEquals(first.hashCode(), grant.apply(FIRST, role).hashCode());
    assertNotEquals(first, grant.apply(FIRST, otherRole));
    assertNotEquals(first, grant.apply(SECOND, role));
    assertNotEquals(first, grant.apply(FIRST, null));
    assertNotEquals(grant.apply(FIRST, null), first);
    assertNotEquals(first, grant.apply(null, role));
    assertNotEquals(grant.apply(null, role), first);
    assertEquals(grant.apply(null, role), grant.apply(null, role));
    assertEquals(grant.apply(null, null).hashCode(), grant.apply(null, null).hashCode());
    assertFalse(first.equals(null));
    assertFalse(first.equals(FIRST));
    assertNotEquals(first.hashCode(), grant.apply(SECOND, role).hashCode());
  }
}
