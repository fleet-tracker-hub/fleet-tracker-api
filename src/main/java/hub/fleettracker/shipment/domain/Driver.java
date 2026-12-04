package hub.fleettracker.shipment.domain;

import java.util.UUID;

public record Driver(
    UUID id,
    String name,
    boolean available
) {
}
