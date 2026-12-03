package hub.fleettracker.shipment.web.dto;

public record QueueItemResponse(
    String id,
    int sequence,
    String status,
    String pickupArea,
    String dropoffArea,
    String windowStart,
    String windowEnd,
    String assignedVehicleId
) {
}
