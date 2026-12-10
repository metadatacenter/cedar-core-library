package org.metadatacenter.server.security.model.user;

import org.jspecify.annotations.Nullable;

public class CedarUserUIResourcePublicationStatusFilter {

  private @Nullable ResourcePublicationStatusFilter publicationStatus;

  public CedarUserUIResourcePublicationStatusFilter() {
  }

  public @Nullable ResourcePublicationStatusFilter getPublicationStatus() {
    return publicationStatus;
  }

  public void setPublicationStatus(@Nullable ResourcePublicationStatusFilter publicationStatus) {
    this.publicationStatus = publicationStatus;
  }
}
