package hub.fleettracker.shipment.web.dto;

import java.util.UUID;

public record ShipmentResponse(
    String id,
    AddressDto pickupAddress,
    String pickupArea,
    AddressDto dropoffAddress,
    String dropoffArea,
    String windowStart,
    String windowEnd,
    String notes,
    String status,
    UUID assignedDriverId,
    String assignedVehicleId,
    AssignmentResponse assignment,
    AssignShipmentResponse.DriverQueueSnippet queue
) {
}
