package com.fulfilment.application.monolith.location;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import jakarta.ws.rs.BadRequestException;
import org.junit.jupiter.api.Test;

public class LocationGatewayTest {

  private final static String LOCATION_IDENTIFIER_1 = "ZWOLLE-001";

  @Test
  public void testWhenResolveExistingLocationShouldReturnLocation() {
    LocationGateway locationGateway = new LocationGateway();

    Location location = locationGateway.resolveByIdentifier(LOCATION_IDENTIFIER_1);

    assertEquals(LOCATION_IDENTIFIER_1, location.getIdentification());
    assertEquals(1, location.getMaxNumberOfWarehouses());
    assertEquals(40, location.getMaxCapacity());
  }

  @Test
  public void testWhenResolveIdentifierWithDifferentCaseShouldReturnLocation() {
    LocationGateway locationGateway = new LocationGateway();

    Location location = locationGateway.resolveByIdentifier(LOCATION_IDENTIFIER_1.toLowerCase());

    assertEquals(LOCATION_IDENTIFIER_1, location.getIdentification());
    assertEquals(1, location.getMaxNumberOfWarehouses());
    assertEquals(40, location.getMaxCapacity());
  }

  @Test
  public void testWhenResolveUnknownLocationShouldThrow() {
    LocationGateway locationGateway = new LocationGateway();

    assertThrows(
        BadRequestException.class,
        () -> locationGateway.resolveByIdentifier("UNKNOWN-001"));
  }
}
