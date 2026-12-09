package org.metadatacenter.server.security.model.user;

import org.jspecify.annotations.Nullable;
import io.swagger.v3.oas.annotations.media.Schema;
import org.metadatacenter.util.json.JsonMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class CedarUserUIPreferences {

  private static final Logger log = LoggerFactory.getLogger(CedarUserUIPreferences.class);

  private CedarUserUIFolderView folderView;

  private CedarUserUIResourceTypeFilters resourceTypeFilters;

  private CedarUserUIResourcePublicationStatusFilter resourcePublicationStatusFilter;

  private CedarUserUIResourceVersionFilter resourceVersionFilter;

  private CedarUserUIInfoPanel infoPanel;

  private CedarUserUIWorkspace workspace;

  private CedarUserUITemplateEditor templateEditor;

  private CedarUserUIMetadataEditor metadataEditor;

  private CedarUserUIMetadataEditorV2 metadataEditorV2;

  private boolean useMetadataEditorV2;

  @Schema(nullable = true)
  private @Nullable String stylesheet;

  // User's preferred date format, as a moment.js-style token (e.g. "MM/DD/YYYY"). Defaults non-null
  // so the value is always present and served up in the user profile.
  private String preferredDateFormat = "MM/DD/YYYY";

  public CedarUserUIPreferences() {
    folderView = new CedarUserUIFolderView();
    resourceTypeFilters = new CedarUserUIResourceTypeFilters();
    resourcePublicationStatusFilter = new CedarUserUIResourcePublicationStatusFilter();
    resourceVersionFilter = new CedarUserUIResourceVersionFilter();
    infoPanel = new CedarUserUIInfoPanel();
    workspace = new CedarUserUIWorkspace();
    templateEditor = new CedarUserUITemplateEditor();
    metadataEditor = new CedarUserUIMetadataEditor();
    metadataEditorV2 = new CedarUserUIMetadataEditorV2();
    useMetadataEditorV2 = false;
  }

  public CedarUserUIPreferences(String jsonSource) {
    this();
    try {
      CedarUserUIPreferences deser = JsonMapper.TOLERANT_MAPPER.readValue(
          jsonSource, CedarUserUIPreferences.class);
      folderView = deser.folderView;
      resourceTypeFilters = deser.resourceTypeFilters;
      resourcePublicationStatusFilter = deser.resourcePublicationStatusFilter;
      resourceVersionFilter = deser.resourceVersionFilter;
      infoPanel = deser.infoPanel;
      // A stored null keeps the defaults; a record written before the object existed reads them anyway.
      if (deser.workspace != null) {
        workspace = deser.workspace;
      }
      templateEditor = deser.templateEditor;
      metadataEditor = deser.metadataEditor;
      metadataEditorV2 = deser.metadataEditorV2;
      useMetadataEditorV2 = deser.useMetadataEditorV2;
      stylesheet = deser.stylesheet;
      if (deser.preferredDateFormat != null) {
        preferredDateFormat = deser.preferredDateFormat;
      }
    } catch (IOException e) {
      // The preferences keep their defaults, which is a survivable outcome; log it so a user
      // reporting that their settings reverted has something to point at.
      log.error("Could not deserialize the stored UI preferences; keeping the defaults", e);
    }
  }

  public CedarUserUIFolderView getFolderView() {
    return folderView;
  }

  public void setFolderView(CedarUserUIFolderView folderView) {
    this.folderView = folderView;
  }

  public CedarUserUIResourceTypeFilters getResourceTypeFilters() {
    return resourceTypeFilters;
  }

  public void setResourceTypeFilters(CedarUserUIResourceTypeFilters resourceTypeFilters) {
    this.resourceTypeFilters = resourceTypeFilters;
  }

  public CedarUserUIResourcePublicationStatusFilter getResourcePublicationStatusFilter() {
    return resourcePublicationStatusFilter;
  }

  public void setResourcePublicationStatusFilter(CedarUserUIResourcePublicationStatusFilter resourcePublicationStatusFilter) {
    this.resourcePublicationStatusFilter = resourcePublicationStatusFilter;
  }

  public CedarUserUIResourceVersionFilter getResourceVersionFilter() {
    return resourceVersionFilter;
  }

  public void setResourceVersionFilter(CedarUserUIResourceVersionFilter resourceVersionFilter) {
    this.resourceVersionFilter = resourceVersionFilter;
  }

  public CedarUserUIInfoPanel getInfoPanel() {
    return infoPanel;
  }

  public void setInfoPanel(CedarUserUIInfoPanel infoPanel) {
    this.infoPanel = infoPanel;
  }

  public CedarUserUIWorkspace getWorkspace() {
    return workspace;
  }

  public void setWorkspace(CedarUserUIWorkspace workspace) {
    this.workspace = workspace;
  }

  public CedarUserUITemplateEditor getTemplateEditor() {
    return templateEditor;
  }

  public void setTemplateEditor(CedarUserUITemplateEditor templateEditor) {
    this.templateEditor = templateEditor;
  }

  public CedarUserUIMetadataEditor getMetadataEditor() {
    return metadataEditor;
  }

  public void setMetadataEditor(CedarUserUIMetadataEditor metadataEditor) {
    this.metadataEditor = metadataEditor;
  }

  public @Nullable String getStylesheet() {
    return stylesheet;
  }

  public void setStylesheet(@Nullable String stylesheet) {
    this.stylesheet = stylesheet;
  }

  public CedarUserUIMetadataEditorV2 getMetadataEditorV2() {
    return metadataEditorV2;
  }

  public void setMetadataEditorV2(CedarUserUIMetadataEditorV2 metadataEditorV2) {
    this.metadataEditorV2 = metadataEditorV2;
  }

  public boolean isUseMetadataEditorV2() {
    return useMetadataEditorV2;
  }

  public void setUseMetadataEditorV2(boolean useMetadataEditorV2) {
    this.useMetadataEditorV2 = useMetadataEditorV2;
  }

  public String getPreferredDateFormat() {
    return preferredDateFormat;
  }

  public void setPreferredDateFormat(String preferredDateFormat) {
    this.preferredDateFormat = preferredDateFormat;
  }
}
