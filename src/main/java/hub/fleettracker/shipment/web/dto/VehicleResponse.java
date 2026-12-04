package hub.fleettracker.shipment.web.dto;

public record VehicleResponse(
    String id,
    String name,
    String kind,
    boolean available
) {
}
