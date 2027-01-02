package org.metadatacenter.server.security.model.user;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.metadatacenter.model.CedarResourceType;
import org.metadatacenter.util.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;

/**
 * The graph stores a user's interface preferences as one JSON string, written by the strict mapper,
 * and Jackson hands that string to the single-argument constructor when it reads the user. The stored
 * spellings of the filter and view values are therefore data that earlier releases wrote.
 */
public class CedarUserUIPreferencesTest {

  private static CedarUserUIPreferences asStoredInTheGraph(String stored) throws Exception {
    return JsonMapper.TOLERANT_MAPPER.readValue(
        JsonMapper.STRICT_MAPPER.writeValueAsString(stored), CedarUserUIPreferences.class);
  }

  @Test
  public void aStoredRecordReadsBackWithEveryValueItHolds() throws Exception {
    CedarUserUIPreferences preferences = asStoredInTheGraph("{"
        + "\"folderView\":{\"currentFolderId\":\"f1\",\"sortBy\":\"name\",\"sortDirection\":\"desc\",\"viewMode\":\"list\"},"
        + "\"resourceTypeFilters\":{\"field\":false,\"element\":true,\"template\":true,\"instance\":false},"
        + "\"resourcePublicationStatusFilter\":{\"publicationStatus\":\"bibo:published\"},"
        + "\"resourceVersionFilter\":{\"version\":\"latest-by-status\"},"
        + "\"infoPanel\":{\"opened\":true,\"activeTab\":\"share\"},"
        + "\"useMetadataEditorV2\":true,\"stylesheet\":\"dark\",\"preferredDateFormat\":\"DD/MM/YYYY\"}");

    Assertions.assertEquals("f1", preferences.getFolderView().getCurrentFolderId());
    Assertions.assertEquals("name", preferences.getFolderView().getSortBy());
    Assertions.assertEquals(SortDirection.DESC, preferences.getFolderView().getSortDirection());
    Assertions.assertEquals(ViewMode.LIST, preferences.getFolderView().getViewMode());
    Assertions.assertTrue(preferences.getResourceTypeFilters().isElement());
    Assertions.assertFalse(preferences.getResourceTypeFilters().isInstance());
    Assertions.assertEquals(ResourcePublicationStatusFilter.PUBLISHED,
        preferences.getResourcePublicationStatusFilter().getPublicationStatus());
    Assertions.assertEquals(ResourceVersionFilter.LATEST_BY_STATUS, preferences.getResourceVersionFilter().getVersion());
    Assertions.assertTrue(preferences.getInfoPanel().isOpened());
    Assertions.assertEquals(CedarUserInfoPanelTab.SHARE, preferences.getInfoPanel().getActiveTab());
    Assertions.assertTrue(preferences.isUseMetadataEditorV2());
    Assertions.assertEquals("dark", preferences.getStylesheet());
    Assertions.assertEquals("DD/MM/YYYY", preferences.getPreferredDateFormat());
  }

  @Test
  public void whatTheGraphWriterStoresReadsBackUnchanged() throws Exception {
    CedarUserUIPreferences preferences = new CedarUserUIPreferences();
    preferences.getFolderView().setViewMode(ViewMode.GRID);
    preferences.getFolderView().setSortDirection(SortDirection.ASC);
    preferences.getResourceVersionFilter().setVersion(ResourceVersionFilter.ALL);
    preferences.getResourcePublicationStatusFilter().setPublicationStatus(ResourcePublicationStatusFilter.DRAFT);
    preferences.getInfoPanel().setActiveTab(CedarUserInfoPanelTab.VERSION);
    preferences.setStylesheet("contrast");
    String stored = JsonMapper.STRICT_MAPPER.writeValueAsString(preferences);

    CedarUserUIPreferences readBack = asStoredInTheGraph(stored);

    Assertions.assertEquals(stored, JsonMapper.STRICT_MAPPER.writeValueAsString(readBack));
  }

  @Test
  public void aRecordStoredBeforeTheDateFormatExistedReadsWithTheDefault() throws Exception {
    CedarUserUIPreferences older = asStoredInTheGraph("{\"stylesheet\":\"dark\"}");
    CedarUserUIPreferences cleared = asStoredInTheGraph("{\"preferredDateFormat\":null}");

    Assertions.assertEquals("MM/DD/YYYY", older.getPreferredDateFormat());
    Assertions.assertEquals("dark", older.getStylesheet());
    Assertions.assertEquals("MM/DD/YYYY", cleared.getPreferredDateFormat());
  }

  @Test
  public void aPropertyFromAnotherReleaseDoesNotCostTheUserTheirPreferences() throws Exception {
    CedarUserUIPreferences preferences = asStoredInTheGraph(
        "{\"stylesheet\":\"dark\",\"addedLater\":{\"x\":1},\"folderView\":{\"viewMode\":\"list\",\"addedLater\":true}}");

    Assertions.assertEquals("dark", preferences.getStylesheet());
    Assertions.assertEquals(ViewMode.LIST, preferences.getFolderView().getViewMode());
  }

  @Test
  public void anUnrecognizedFilterValueReadsAsNoFilterAndKeepsTheRest() throws Exception {
    CedarUserUIPreferences preferences = asStoredInTheGraph("{\"stylesheet\":\"dark\","
        + "\"resourceVersionFilter\":{\"version\":\"newest\"},"
        + "\"resourcePublicationStatusFilter\":{\"publicationStatus\":\"bibo:retracted\"},"
        + "\"infoPanel\":{\"opened\":true,\"activeTab\":\"history\"}}");

    Assertions.assertNull(preferences.getResourceVersionFilter().getVersion());
    Assertions.assertNull(preferences.getResourcePublicationStatusFilter().getPublicationStatus());
    Assertions.assertNull(preferences.getInfoPanel().getActiveTab());
    Assertions.assertTrue(preferences.getInfoPanel().isOpened());
    Assertions.assertEquals("dark", preferences.getStylesheet());
  }

  @Test
  public void anUnrecognizedViewModeOrSortDirectionCostsOnlyThatValue() throws Exception {
    CedarUserUIPreferences preferences = asStoredInTheGraph("{\"stylesheet\":\"dark\","
        + "\"folderView\":{\"viewMode\":\"tiles\",\"sortDirection\":\"sideways\",\"sortBy\":\"name\"}}");

    Assertions.assertEquals("dark", preferences.getStylesheet());
    Assertions.assertNotNull(preferences.getFolderView());
    Assertions.assertNull(preferences.getFolderView().getViewMode());
    Assertions.assertNull(preferences.getFolderView().getSortDirection());
    Assertions.assertEquals("name", preferences.getFolderView().getSortBy());
  }

  @Test
  public void aRecordStoredBeforeTheWorkspaceListingExistedReadsWithItsDefaults() throws Exception {
    CedarUserUIPreferences older = asStoredInTheGraph("{\"stylesheet\":\"dark\"}");
    CedarUserUIPreferences cleared = asStoredInTheGraph("{\"workspace\":null}");

    for (CedarUserUIPreferences preferences : new CedarUserUIPreferences[]{older, cleared}) {
      CedarUserUIWorkspace workspace = preferences.getWorkspace();
      Assertions.assertTrue(workspace.getResourceTypes().isEmpty());
      Assertions.assertNull(workspace.getModified());
      Assertions.assertEquals(ResourceVersionFilter.ALL, workspace.getVersion());
      Assertions.assertEquals(ResourceSortField.NAME, workspace.getSortBy());
      Assertions.assertEquals(SortDirection.ASC, workspace.getSortDirection());
      Assertions.assertFalse(workspace.isFoldersFirst());
      Assertions.assertEquals(ViewMode.GRID, workspace.getViewMode());
      Assertions.assertTrue(workspace.getFilters().isEmpty());
    }
  }

  @Test
  public void theWorkspaceListingReadsBackWithEveryChoiceItHolds() throws Exception {
    CedarUserUIPreferences preferences = asStoredInTheGraph("{\"workspace\":{"
        + "\"resourceTypes\":[\"folder\",\"template\"],\"modified\":\"custom\","
        + "\"modifiedAfter\":\"2026-01-31\",\"modifiedBefore\":\"2026-10-23\",\"version\":\"latest\","
        + "\"sortBy\":\"lastUpdatedOnTS\",\"sortDirection\":\"desc\",\"foldersFirst\":true,\"viewMode\":\"list\"}}");

    CedarUserUIWorkspace workspace = preferences.getWorkspace();
    Assertions.assertEquals(List.of(CedarResourceType.FOLDER, CedarResourceType.TEMPLATE), workspace.getResourceTypes());
    Assertions.assertEquals(ResourceModifiedFilter.CUSTOM, workspace.getModified());
    Assertions.assertEquals(LocalDate.of(2026, 1, 31), workspace.getModifiedAfter());
    Assertions.assertEquals(LocalDate.of(2026, 10, 23), workspace.getModifiedBefore());
    Assertions.assertEquals(ResourceVersionFilter.LATEST, workspace.getVersion());
    Assertions.assertEquals(ResourceSortField.LAST_UPDATED_ON, workspace.getSortBy());
    Assertions.assertEquals(SortDirection.DESC, workspace.getSortDirection());
    Assertions.assertTrue(workspace.isFoldersFirst());
    Assertions.assertEquals(ViewMode.LIST, workspace.getViewMode());
    String stored = JsonMapper.STRICT_MAPPER.writeValueAsString(preferences);
    Assertions.assertTrue(stored.contains("\"modifiedAfter\":\"2026-01-31\""), stored);
    Assertions.assertEquals(stored, JsonMapper.STRICT_MAPPER.writeValueAsString(asStoredInTheGraph(stored)));
  }

  @Test
  public void theWorkspaceFiltersReadBackInTheOrderTheyWereSet() throws Exception {
    CedarUserUIPreferences preferences = asStoredInTheGraph("{\"workspace\":{\"filters\":{"
        + "\"publication_status\":\"draft\",\"owned_by\":\"me\",\"answer\":\"Female|Male\"}}}");

    Assertions.assertEquals(List.of("publication_status", "owned_by", "answer"),
        List.copyOf(preferences.getWorkspace().getFilters().keySet()));
    Assertions.assertEquals("Female|Male", preferences.getWorkspace().getFilters().get("answer"));
    String stored = JsonMapper.STRICT_MAPPER.writeValueAsString(preferences);
    Assertions.assertEquals(stored, JsonMapper.STRICT_MAPPER.writeValueAsString(asStoredInTheGraph(stored)));

    Assertions.assertTrue(asStoredInTheGraph("{\"workspace\":{\"filters\":null}}").getWorkspace().getFilters().isEmpty());
  }

  @Test
  public void anUnrecognizedWorkspaceValueCostsOnlyThatValue() throws Exception {
    CedarUserUIPreferences preferences = asStoredInTheGraph("{\"stylesheet\":\"dark\",\"workspace\":{"
        + "\"resourceTypes\":[\"dataset\",\"field\"],\"modified\":\"quarter\",\"sortBy\":\"size\",\"viewMode\":\"list\"}}");

    Assertions.assertEquals(List.of(CedarResourceType.FIELD), preferences.getWorkspace().getResourceTypes());
    Assertions.assertNull(preferences.getWorkspace().getModified());
    Assertions.assertNull(preferences.getWorkspace().getSortBy());
    Assertions.assertEquals(ViewMode.LIST, preferences.getWorkspace().getViewMode());
    Assertions.assertEquals("dark", preferences.getStylesheet());
  }

  @Test
  public void aStoredRecordThatCannotBeReadLeavesTheDefaults() throws Exception {
    CedarUserUIPreferences preferences = asStoredInTheGraph("{\"stylesheet\":");
    CedarUserUIPreferences defaults = new CedarUserUIPreferences();

    Assertions.assertEquals(JsonMapper.STRICT_MAPPER.writeValueAsString(defaults),
        JsonMapper.STRICT_MAPPER.writeValueAsString(preferences));
    Assertions.assertNotNull(preferences.getFolderView());
    Assertions.assertNotNull(preferences.getResourceTypeFilters());
  }
}
