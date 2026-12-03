package hub.fleettracker.shipment.repository;

import hub.fleettracker.shipment.domain.Shipment;
import hub.fleettracker.shipment.domain.ShipmentStatus;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface ShipmentRepository {

  Optional<Shipment> findById(String shipmentId);

  Collection<Shipment> findAll();

  Collection<Shipment> findByStatus(ShipmentStatus status);

  Collection<Shipment> findByDriver(UUID driverId);

  Shipment save(Shipment shipment);
}
