package hub.fleettracker.shipment.web.dto;

import java.util.List;

public record ItemListResponse<T>(List<T> items) {
}
