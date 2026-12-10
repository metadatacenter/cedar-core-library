package org.metadatacenter.model;

import org.jspecify.annotations.Nullable;
import org.metadatacenter.server.security.model.permission.category.CategoryRole;
import org.metadatacenter.server.security.model.permission.resource.ResourceRole;

public enum RelationLabel {

  OWNS(PlainLabels.OWNS, null, null),
  CONTAINS(PlainLabels.CONTAINS, null, null),
  MEMBEROF(PlainLabels.MEMBEROF, null, null),
  EDITOR_ROLE(PlainLabels.EDITOR_ROLE, ResourceRole.EDITOR, CategoryRole.EDITOR),
  VIEWER_ROLE(PlainLabels.VIEWER_ROLE, ResourceRole.VIEWER, CategoryRole.VIEWER),
  MANAGER_ROLE(PlainLabels.MANAGER_ROLE, ResourceRole.MANAGER, CategoryRole.MANAGER),
  CLASSIFIER_ROLE(PlainLabels.CLASSIFIER_ROLE, null, CategoryRole.CLASSIFIER),
  ADMINISTERS(PlainLabels.ADMINISTERS, null, null),
  PREVIOUSVERSION(PlainLabels.PREVIOUSVERSION, null, null),
  DERIVEDFROM(PlainLabels.DERIVEDFROM, null, null),
  //
  CONTAINSCATEGORY(PlainLabels.CONTAINSCATEGORY, null, null),
  OWNSCATEGORY(PlainLabels.OWNSCATEGORY, null, null),
  CONTAINSARTIFACT(PlainLabels.CONTAINSARTIFACT, null, null),
  INCLUDES(PlainLabels.INCLUDES, null, null);

  public static class PlainLabels {
    public static final String OWNS = "OWNS";
    public static final String CONTAINS = "CONTAINS";
    public static final String MEMBEROF = "MEMBEROF";
    public static final String EDITOR_ROLE = "EDITOR_ROLE";
    public static final String VIEWER_ROLE = "VIEWER_ROLE";
    public static final String MANAGER_ROLE = "MANAGER_ROLE";
    public static final String CLASSIFIER_ROLE = "CLASSIFIER_ROLE";
    public static final String ADMINISTERS = "ADMINISTERS";
    public static final String PREVIOUSVERSION = "PREVIOUSVERSION";
    public static final String DERIVEDFROM = "DERIVEDFROM";
    //
    public static final String CONTAINSCATEGORY = "CONTAINSCATEGORY";
    public static final String OWNSCATEGORY = "OWNSCATEGORY";
    public static final String CONTAINSARTIFACT = "CONTAINSARTIFACT";
    public static final String INCLUDES = "INCLUDES";
  }

  private final String value;
  // The role a permission relation grants, for the relations that grant one.
  private final @Nullable ResourceRole resourceRole;
  private final @Nullable CategoryRole categoryRole;

  RelationLabel(String value, @Nullable ResourceRole resourceRole,
                @Nullable CategoryRole categoryRole) {
    this.value = value;
    this.resourceRole = resourceRole;
    this.categoryRole = categoryRole;
  }

  public String getValue() {
    return value;
  }

  public @Nullable CategoryRole getCategoryRole() {
    return categoryRole;
  }

  public @Nullable ResourceRole getResourceRole() {
    return resourceRole;
  }

  public static @Nullable RelationLabel forValue(String type) {
    for (RelationLabel t : values()) {
      if (t.getValue().equals(type)) {
        return t;
      }
    }
    return null;
  }

  public static @Nullable RelationLabel forResourceRole(ResourceRole role) {
    if (role == null) {
      return null;
    }
    return switch (role) {
      case VIEWER -> VIEWER_ROLE;
      case EDITOR -> EDITOR_ROLE;
      case MANAGER -> MANAGER_ROLE;
    };
  }

  public static @Nullable RelationLabel forCategoryRole(CategoryRole role) {
    if (role == null) {
      return null;
    }
    return switch (role) {
      case VIEWER -> VIEWER_ROLE;
      case CLASSIFIER -> CLASSIFIER_ROLE;
      case EDITOR -> EDITOR_ROLE;
      case MANAGER -> MANAGER_ROLE;
    };
  }

  @Override
  public String toString() {
    return value;
  }
}
