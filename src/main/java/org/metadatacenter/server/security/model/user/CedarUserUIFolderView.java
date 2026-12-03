package org.metadatacenter.server.security.model.user;

import io.swagger.v3.oas.annotations.media.Schema;
public class CedarUserUIFolderView {

  @Schema(nullable = true)
  private String currentFolderId;

  @Schema(nullable = true)
  private String sortBy;

  @Schema(nullable = true)
  private SortDirection sortDirection;

  @Schema(nullable = true)
  private ViewMode viewMode;

  public CedarUserUIFolderView() {
  }

  public String getCurrentFolderId() {
    return currentFolderId;
  }

  public void setCurrentFolderId(String currentFolderId) {
    this.currentFolderId = currentFolderId;
  }

  public String getSortBy() {
    return sortBy;
  }

  public void setSortBy(String sortBy) {
    this.sortBy = sortBy;
  }

  public SortDirection getSortDirection() {
    return sortDirection;
  }

  public void setSortDirection(SortDirection sortDirection) {
    this.sortDirection = sortDirection;
  }

  public ViewMode getViewMode() {
    return viewMode;
  }

  public void setViewMode(ViewMode viewMode) {
    this.viewMode = viewMode;
  }
}
