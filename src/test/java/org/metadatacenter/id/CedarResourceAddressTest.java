package org.metadatacenter.id;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A client addresses a CEDAR resource on a CEDAR host by its collection and its UUID, and a route
 * that already names the collection takes the UUID alone. Any other identifier is passed through
 * whole, so a resource on a foreign host is never mistaken for a local one.
 */
class CedarResourceAddressTest {

  private static final String UUID = "0f5a3b0e-6f1a-4d1b-9c2e-1a2b3c4d5e6f";

  @ParameterizedTest
  @CsvSource({
      "https://repo.metadatacenter.org/folders/" + UUID + ",folders/" + UUID + "," + UUID,
      "https://repo.metadatacenter.orgx/templates/" + UUID + ",templates/" + UUID + "," + UUID,
      "http://repo.metadatacenter.orgy/template-elements/" + UUID + ",template-elements/" + UUID + "," + UUID,
      "https://repo.metadatacenter.org/template-fields/" + UUID + ",template-fields/" + UUID + "," + UUID,
      "https://repo.metadatacenter.org/template-instances/" + UUID + ",template-instances/" + UUID + "," + UUID,
      "https://repo.metadatacenter.orgx/value-constraints/" + UUID + ",value-constraints/" + UUID + "," + UUID
  })
  void aCedarIdentifierIsAddressedByItsCollectionAndUuid(String id, String selector, String pathId) {
    assertEquals(selector, CedarResourceAddress.selector(id));
    assertEquals(pathId, CedarResourceAddress.pathId(id));
  }

  @ParameterizedTest
  @CsvSource({
      "https://repo.example.org/templates/" + UUID,
      "https://repo.metadatacenter.org/users/" + UUID,
      "https://repo.metadatacenter.org/templates/not-a-uuid",
      "https://repo.metadatacenter.org/templates/" + UUID + "/extra",
      "https://repo.example.org/value-constraints/" + UUID,
      "https://repo.metadatacenter.org/value-domains/" + UUID,
      "https://repo.metadatacenter.org/value-constraints/not-a-uuid"
  })
  void anyOtherIdentifierIsPassedThroughWhole(String id) {
    assertEquals(id, CedarResourceAddress.selector(id));
    assertEquals(id, CedarResourceAddress.pathId(id));
  }
}
