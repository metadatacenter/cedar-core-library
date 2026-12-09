package org.metadatacenter.server.security.model.user;

import org.jspecify.annotations.Nullable;

public class CedarUserUIResourceVersionFilter {

  private @Nullable ResourceVersionFilter version;

  public CedarUserUIResourceVersionFilter() {
  }

  public @Nullable ResourceVersionFilter getVersion() {
    return version;
  }

  public void setVersion(@Nullable ResourceVersionFilter version) {
    this.version = version;
  }
}
