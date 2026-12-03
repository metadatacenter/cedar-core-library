package org.metadatacenter.server.security.model.permission;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.metadatacenter.error.CedarErrorKey;
import org.metadatacenter.server.security.model.auth.CurrentUserCategoryPermissions;
import org.metadatacenter.server.security.model.auth.CurrentUserResourcePermissions;
import org.metadatacenter.server.security.model.permission.category.CategoryAuthority;
import org.metadatacenter.server.security.model.permission.category.CategoryCapability;
import org.metadatacenter.server.security.model.permission.category.CategoryRole;
import org.metadatacenter.server.security.model.permission.resource.ResourceAction;
import org.metadatacenter.server.security.model.permission.resource.ResourceCapability;
import org.metadatacenter.server.security.model.permission.resource.ResourceRole;

import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import static java.util.Map.entry;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The current user's permissions on a resource or a category, answered one question at a time.
 *
 * <p>Each yes-or-no answer reads exactly one effective capability or one available action. A
 * capability that answers a different question must not change the answer, so each case grants a
 * single capability and checks every question.</p>
 */
class CurrentUserPermissionProjectionTest {

  private static final Map<String, Predicate<CurrentUserResourcePermissions>> RESOURCE_QUESTIONS = Map.ofEntries(
      entry("canRead", CurrentUserResourcePermissions::isCanRead),
      entry("canView", CurrentUserResourcePermissions::isCanView),
      entry("canEdit", CurrentUserResourcePermissions::isCanEdit),
      entry("canCreate", CurrentUserResourcePermissions::isCanCreate),
      entry("canDelete", CurrentUserResourcePermissions::isCanDelete),
      entry("canShare", CurrentUserResourcePermissions::isCanShare),
      entry("canManageGrants", CurrentUserResourcePermissions::isCanManageGrants),
      entry("canMove", CurrentUserResourcePermissions::isCanMove),
      entry("canManageOpenView", CurrentUserResourcePermissions::isCanManageOpenView),
      entry("canTransferOwnership", CurrentUserResourcePermissions::isCanTransferOwnership),
      entry("canChangeOwner", CurrentUserResourcePermissions::isCanChangeOwner));

  private static final Map<String, Set<ResourceCapability>> RESOURCE_ANSWERED_BY = Map.ofEntries(
      entry("canRead", Set.of(ResourceCapability.READ_RESOURCE)),
      entry("canView", Set.of(ResourceCapability.READ_RESOURCE)),
      entry("canEdit", Set.of(ResourceCapability.UPDATE_RESOURCE)),
      entry("canCreate", Set.of(ResourceCapability.CREATE_IN_FOLDER)),
      entry("canDelete", Set.of(ResourceCapability.DELETE_RESOURCE)),
      entry("canShare", Set.of(ResourceCapability.MANAGE_GRANTS)),
      entry("canManageGrants", Set.of(ResourceCapability.MANAGE_GRANTS)),
      entry("canMove", Set.of(ResourceCapability.MOVE_RESOURCE)),
      entry("canManageOpenView", Set.of(ResourceCapability.MANAGE_OPENVIEW)),
      entry("canTransferOwnership", Set.of(ResourceCapability.TRANSFER_OWNERSHIP)),
      entry("canChangeOwner", Set.of(ResourceCapability.TRANSFER_OWNERSHIP)));

  private static final Map<String, Predicate<CurrentUserResourcePermissions>> ACTION_QUESTIONS = Map.of(
      "canCreateDraft", CurrentUserResourcePermissions::isCanCreateDraft,
      "canPublish", CurrentUserResourcePermissions::isCanPublish,
      "canPopulate", CurrentUserResourcePermissions::isCanPopulate,
      "canCopy", CurrentUserResourcePermissions::isCanCopy,
      "canMakeOpen", CurrentUserResourcePermissions::isCanMakeOpen,
      "canMakeNotOpen", CurrentUserResourcePermissions::isCanMakeNotOpen);

  private static final Map<String, ResourceAction> ACTION_ANSWERED_BY = Map.of(
      "canCreateDraft", ResourceAction.CREATE_DRAFT,
      "canPublish", ResourceAction.PUBLISH,
      "canPopulate", ResourceAction.POPULATE,
      "canCopy", ResourceAction.COPY_FROM_RESOURCE,
      "canMakeOpen", ResourceAction.ENABLE_OPENVIEW,
      "canMakeNotOpen", ResourceAction.DISABLE_OPENVIEW);

  private static final Map<String, Predicate<CurrentUserCategoryPermissions>> CATEGORY_QUESTIONS = Map.ofEntries(
      entry("canRead", CurrentUserCategoryPermissions::isCanRead),
      entry("canDelete", CurrentUserCategoryPermissions::isCanDelete),
      entry("canShare", CurrentUserCategoryPermissions::isCanShare),
      entry("canChangeOwner", CurrentUserCategoryPermissions::isCanChangeOwner),
      entry("canAttach", CurrentUserCategoryPermissions::isCanAttach),
      entry("canDetach", CurrentUserCategoryPermissions::isCanDetach),
      entry("canEdit", CurrentUserCategoryPermissions::isCanEdit),
      entry("canCreateChild", CurrentUserCategoryPermissions::isCanCreateChild),
      entry("canManageGrants", CurrentUserCategoryPermissions::isCanManageGrants),
      entry("canMove", CurrentUserCategoryPermissions::isCanMove),
      entry("canTransferOwnership", CurrentUserCategoryPermissions::isCanTransferOwnership));

  private static final Map<String, CategoryCapability> CATEGORY_ANSWERED_BY = Map.ofEntries(
      entry("canRead", CategoryCapability.READ_CATEGORY),
      entry("canDelete", CategoryCapability.DELETE_CATEGORY),
      entry("canShare", CategoryCapability.MANAGE_GRANTS),
      entry("canChangeOwner", CategoryCapability.TRANSFER_OWNERSHIP),
      entry("canAttach", CategoryCapability.ATTACH_CATEGORY),
      entry("canDetach", CategoryCapability.DETACH_CATEGORY),
      entry("canEdit", CategoryCapability.UPDATE_CATEGORY),
      entry("canCreateChild", CategoryCapability.CREATE_CHILD_CATEGORY),
      entry("canManageGrants", CategoryCapability.MANAGE_GRANTS),
      entry("canMove", CategoryCapability.MOVE_CATEGORY),
      entry("canTransferOwnership", CategoryCapability.TRANSFER_OWNERSHIP));

  @ParameterizedTest
  @EnumSource(ResourceCapability.class)
  void eachResourceQuestionReadsOnlyItsOwnCapability(ResourceCapability granted) {
    CurrentUserResourcePermissions permissions = new CurrentUserResourcePermissions();
    permissions.setCapabilities(Set.of(granted));

    RESOURCE_QUESTIONS.forEach((question, answer) -> assertEquals(
        RESOURCE_ANSWERED_BY.get(question).contains(granted), answer.test(permissions), question));
  }

  @ParameterizedTest
  @EnumSource(ResourceAction.class)
  void eachActionQuestionReadsOnlyItsOwnAction(ResourceAction available) {
    CurrentUserResourcePermissions permissions = new CurrentUserResourcePermissions();
    permissions.setAvailableActions(Set.of(available));

    ACTION_QUESTIONS.forEach((question, answer) -> assertEquals(
        ACTION_ANSWERED_BY.get(question) == available, answer.test(permissions), question));
  }

  @Test
  void aResourceWithNoCapabilitiesAnswersNoToEveryQuestion() {
    CurrentUserResourcePermissions permissions = new CurrentUserResourcePermissions();

    RESOURCE_QUESTIONS.forEach((question, answer) -> assertFalse(answer.test(permissions), question));
    ACTION_QUESTIONS.forEach((question, answer) -> assertFalse(answer.test(permissions), question));
    assertFalse(permissions.isCanWrite());
  }

  @Test
  void writingAResourceTakesBothUpdateAndGrantManagement() {
    assertFalse(resourceWith(ResourceCapability.UPDATE_RESOURCE).isCanWrite());
    assertFalse(resourceWith(ResourceCapability.MANAGE_GRANTS).isCanWrite());
    assertTrue(resourceWith(ResourceCapability.UPDATE_RESOURCE, ResourceCapability.MANAGE_GRANTS).isCanWrite());
  }

  @Test
  void theReportedResourceRoleIsTheHeldRole() {
    CurrentUserResourcePermissions permissions = new CurrentUserResourcePermissions();
    permissions.setRole(ResourceRole.EDITOR);

    assertSame(ResourceRole.EDITOR, permissions.getCurrentUserRole());
  }

  @Test
  void theResourceRefusalReasonsForDraftAndPublishAreKeptApart() {
    CurrentUserResourcePermissions permissions = new CurrentUserResourcePermissions();
    assertNull(permissions.getCreateDraftErrorKey());
    assertNull(permissions.getPublishErrorKey());

    permissions.setCreateDraftErrorKey(CedarErrorKey.CREATE_DRAFT_ONLY_FROM_PUBLISHED);
    permissions.setPublishErrorKey(CedarErrorKey.PUBLISH_ONLY_DRAFT);

    assertSame(CedarErrorKey.CREATE_DRAFT_ONLY_FROM_PUBLISHED, permissions.getCreateDraftErrorKey());
    assertSame(CedarErrorKey.PUBLISH_ONLY_DRAFT, permissions.getPublishErrorKey());
  }

  @ParameterizedTest
  @EnumSource(CategoryCapability.class)
  void eachCategoryQuestionReadsOnlyItsOwnCapability(CategoryCapability granted) {
    CurrentUserCategoryPermissions permissions = new CurrentUserCategoryPermissions();
    permissions.setCapabilities(Set.of(granted));

    CATEGORY_QUESTIONS.forEach((question, answer) -> assertEquals(
        CATEGORY_ANSWERED_BY.get(question) == granted, answer.test(permissions), question));
    assertFalse(permissions.isCanWrite(), "canWrite");
  }

  @Test
  void writingACategoryTakesBothUpdateAndGrantManagement() {
    CurrentUserCategoryPermissions permissions = new CurrentUserCategoryPermissions();
    permissions.setCapabilities(Set.of(CategoryCapability.UPDATE_CATEGORY, CategoryCapability.MANAGE_GRANTS));

    assertTrue(permissions.isCanWrite());
  }

  @Test
  void appliedCategoryAccessReportsOwnershipRoleAndTheEffectiveCapabilities() {
    CurrentUserCategoryPermissions permissions = new CurrentUserCategoryPermissions();

    permissions.applyAccess(new CategoryAuthority(CategoryRole.CLASSIFIER, true),
        Set.of(CategoryCapability.READ_CATEGORY));

    assertTrue(permissions.isOwner());
    assertSame(CategoryRole.CLASSIFIER, permissions.getRole());
    assertSame(CategoryRole.CLASSIFIER, permissions.getCurrentUserRole());
    assertEquals(Set.of(CategoryCapability.READ_CATEGORY), permissions.getCapabilities());
  }

  @Test
  void theCategoryRefusalReasonsForDraftAndPublishAreKeptApart() {
    CurrentUserCategoryPermissions permissions = new CurrentUserCategoryPermissions();
    assertNull(permissions.getCreateDraftErrorKey());
    assertNull(permissions.getPublishErrorKey());

    permissions.setCreateDraftErrorKey(CedarErrorKey.CREATE_DRAFT_ONLY_FROM_PUBLISHED);
    permissions.setPublishErrorKey(CedarErrorKey.PUBLISH_ONLY_DRAFT);

    assertSame(CedarErrorKey.CREATE_DRAFT_ONLY_FROM_PUBLISHED, permissions.getCreateDraftErrorKey());
    assertSame(CedarErrorKey.PUBLISH_ONLY_DRAFT, permissions.getPublishErrorKey());
  }

  private static CurrentUserResourcePermissions resourceWith(ResourceCapability... capabilities) {
    CurrentUserResourcePermissions permissions = new CurrentUserResourcePermissions();
    permissions.setCapabilities(Set.of(capabilities));
    return permissions;
  }
}
