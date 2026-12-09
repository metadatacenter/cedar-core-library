package org.metadatacenter.server.security.model.user;

import org.jspecify.annotations.Nullable;
import io.swagger.v3.oas.annotations.media.Schema;
public class CedarUserUIFolderView {

  @Schema(nullable = true)
  private @Nullable String currentFolderId;

  @Schema(nullable = true)
  private @Nullable String sortBy;

  @Schema(nullable = true)
  private @Nullable SortDirection sortDirection;

  @Schema(nullable = true)
  private @Nullable ViewMode viewMode;

  public CedarUserUIFolderView() {
  }

  public @Nullable String getCurrentFolderId() {
    return currentFolderId;
  }

  public void setCurrentFolderId(@Nullable String currentFolderId) {
    this.currentFolderId = currentFolderId;
  }

  public @Nullable String getSortBy() {
    return sortBy;
  }

  public void setSortBy(@Nullable String sortBy) {
    this.sortBy = sortBy;
  }

  public @Nullable SortDirection getSortDirection() {
    return sortDirection;
  }

  public void setSortDirection(@Nullable SortDirection sortDirection) {
    this.sortDirection = sortDirection;
  }

  public @Nullable ViewMode getViewMode() {
    return viewMode;
  }

  public void setViewMode(@Nullable ViewMode viewMode) {
    this.viewMode = viewMode;
  }
}
