package hub.fleettracker.shipment.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AssignShipmentRequest(
    @NotNull UUID driverId,
    @NotBlank String vehicleId,
    String notes
) {
}
