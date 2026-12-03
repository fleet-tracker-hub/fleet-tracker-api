package hub.fleettracker.shipment.web.dto;

import java.util.UUID;

public record DriverResponse(
    UUID id,
    String name,
    boolean available
) {
}
