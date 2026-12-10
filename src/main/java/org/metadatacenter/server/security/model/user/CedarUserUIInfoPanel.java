package org.metadatacenter.server.security.model.user;

import org.jspecify.annotations.Nullable;

public class CedarUserUIInfoPanel {

  private boolean opened;
  private @Nullable CedarUserInfoPanelTab activeTab;

  public CedarUserUIInfoPanel() {
  }

  public boolean isOpened() {
    return opened;
  }

  public void setOpened(boolean opened) {
    this.opened = opened;
  }

  public @Nullable CedarUserInfoPanelTab getActiveTab() {
    return activeTab;
  }

  public void setActiveTab(@Nullable CedarUserInfoPanelTab activeTab) {
    this.activeTab = activeTab;
  }
}
