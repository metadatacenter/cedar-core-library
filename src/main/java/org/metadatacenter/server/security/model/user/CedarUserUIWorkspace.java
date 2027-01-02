package org.metadatacenter.server.security.model.user;

import org.jspecify.annotations.Nullable;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import org.metadatacenter.model.CedarResourceType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How the Workspace lists a folder, a search or a shared view: which artifacts it shows, in what
 * order, and as a grid or a list. The legacy Workbench keeps its own choices in the folder view and
 * filter objects beside this one. The two read their type and version filters differently, so
 * neither writes the other's.
 */
public class CedarUserUIWorkspace {

  // The kinds of artifact listed. An empty list lists every kind. A kind this release does not know
  // is dropped, as an unknown value elsewhere in the preferences costs only itself.
  @JsonFormat(with = JsonFormat.Feature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)
  @JsonSetter(contentNulls = Nulls.SKIP)
  @ArraySchema(schema = @Schema(type = "string",
      allowableValues = {"folder", "field", "element", "template", "instance", "value-constraint"}))
  private List<CedarResourceType> resourceTypes = new ArrayList<>();

  // The last-modified range, or null for any date. The bounds apply only to a custom range.
  @Schema(nullable = true)
  private @Nullable ResourceModifiedFilter modified;

  @Schema(nullable = true)
  private @Nullable LocalDate modifiedAfter;

  @Schema(nullable = true)
  private @Nullable LocalDate modifiedBefore;

  // The filters the Workspace adds from its More filters menu, in the order the user set them. Each is
  // the query parameter that carries it in the Workspace's address, with its value.
  @Schema(description = "The other filters of the listing, in the order they were set, each keyed by the "
      + "query parameter of the Workspace address that carries it")
  private Map<String, String> filters = new LinkedHashMap<>();

  private ResourceVersionFilter version = ResourceVersionFilter.ALL;

  private ResourceSortField sortBy = ResourceSortField.NAME;

  private SortDirection sortDirection = SortDirection.ASC;

  private boolean foldersFirst;

  private ViewMode viewMode = ViewMode.GRID;

  public CedarUserUIWorkspace() {
  }

  public List<CedarResourceType> getResourceTypes() {
    return resourceTypes;
  }

  public void setResourceTypes(List<CedarResourceType> resourceTypes) {
    this.resourceTypes = resourceTypes;
  }

  public @Nullable ResourceModifiedFilter getModified() {
    return modified;
  }

  public void setModified(@Nullable ResourceModifiedFilter modified) {
    this.modified = modified;
  }

  public @Nullable LocalDate getModifiedAfter() {
    return modifiedAfter;
  }

  public void setModifiedAfter(@Nullable LocalDate modifiedAfter) {
    this.modifiedAfter = modifiedAfter;
  }

  public @Nullable LocalDate getModifiedBefore() {
    return modifiedBefore;
  }

  public void setModifiedBefore(@Nullable LocalDate modifiedBefore) {
    this.modifiedBefore = modifiedBefore;
  }

  public Map<String, String> getFilters() {
    return filters;
  }

  // A record stored before these filters existed holds none of them.
  @JsonSetter(nulls = Nulls.SKIP, contentNulls = Nulls.SKIP)
  public void setFilters(Map<String, String> filters) {
    this.filters = filters;
  }

  public ResourceVersionFilter getVersion() {
    return version;
  }

  public void setVersion(ResourceVersionFilter version) {
    this.version = version;
  }

  public ResourceSortField getSortBy() {
    return sortBy;
  }

  public void setSortBy(ResourceSortField sortBy) {
    this.sortBy = sortBy;
  }

  public SortDirection getSortDirection() {
    return sortDirection;
  }

  public void setSortDirection(SortDirection sortDirection) {
    this.sortDirection = sortDirection;
  }

  public boolean isFoldersFirst() {
    return foldersFirst;
  }

  public void setFoldersFirst(boolean foldersFirst) {
    this.foldersFirst = foldersFirst;
  }

  public ViewMode getViewMode() {
    return viewMode;
  }

  public void setViewMode(ViewMode viewMode) {
    this.viewMode = viewMode;
  }
}
