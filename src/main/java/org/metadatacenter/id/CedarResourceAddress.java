package org.metadatacenter.id;

/** Client-side HTTP addressing; never use these helpers to rewrite artifact documents. */
public final class CedarResourceAddress {
  private CedarResourceAddress() {}

  private static final String COLLECTIONS =
      "(folders|templates|template-elements|template-fields|template-instances|value-constraints)";
  private static final String UUID =
      "([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})";

  /** Keep the type visible in query parameters and command bodies. Legacy hosts stay absolute. */
  public static String selector(String id) {
    return id.replaceFirst("^https?://repo\\.metadatacenter\\.org[xy]?/" + COLLECTIONS + "/" + UUID + "$", "$1/$2");
  }

  /** The collection prefix is already part of the route. */
  public static String pathId(String id) {
    return selector(id).replaceFirst("^" + COLLECTIONS + "/" + UUID + "$", "$2");
  }
}
