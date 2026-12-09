package com.fulfilment.application.monolith.location;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class LocationGateway implements LocationResolver {

  private static final List<Location> locations = new ArrayList<>();

  static {
    locations.add(location("ZWOLLE-001", 1, 40));
    locations.add(location("ZWOLLE-002", 2, 50));
    locations.add(location("AMSTERDAM-001", 5, 100));
    locations.add(location("AMSTERDAM-002", 3, 75));
    locations.add(location("TILBURG-001", 1, 40));
    locations.add(location("HELMOND-001", 1, 45));
    locations.add(location("EINDHOVEN-001", 2, 70));
    locations.add(location("VETSBY-001", 1, 90));
  }

  @Override
  public Location resolveByIdentifier(String identifier) {
    var location = locations.stream().filter(l -> l.getIdentification()
                    .equalsIgnoreCase(identifier)).findFirst()
            .orElse(null);
    if (location != null) {
      return location;
    }
    throw new BadRequestException("Unknown warehouse location: " + identifier);
  }

  private static Location location(String identification, int maxWarehouses, int maxCapacity) {
    return Location.builder()
        .identification(identification)
        .maxNumberOfWarehouses(maxWarehouses)
        .maxCapacity(maxCapacity)
        .build();
  }
}
