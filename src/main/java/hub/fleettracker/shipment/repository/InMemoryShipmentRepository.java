package hub.fleettracker.shipment.repository;

import hub.fleettracker.shipment.domain.Address;
import hub.fleettracker.shipment.domain.Shipment;
import hub.fleettracker.shipment.domain.ShipmentStatus;
import jakarta.annotation.PostConstruct;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryShipmentRepository implements ShipmentRepository {

  public static final String SHIPMENT_1 = "PL-1042";
  public static final String SHIPMENT_2 = "PL-1043";
  public static final String VEHICLE_VAN_18 = "veh_van_18";
  public static final String VEHICLE_SPRINTER_4 = "veh_sprinter_4";

  private final Map<String, Shipment> shipments = new ConcurrentHashMap<>();

  @PostConstruct
  void seed() {
    reset();
  }

  /** Clears and reseeds demo Peach Line shipments (tests / local reset). */
  public void reset() {
    shipments.clear();
    save(new Shipment(
        SHIPMENT_1,
        new Address("931 Monroe Dr NE", "Atlanta", "GA", "30308"),
        "Midtown",
        new Address("660 Irwin St NE", "Atlanta", "GA", "30312"),
        "Old Fourth Ward",
        "09:00",
        "11:00",
        "Buzz suite 4B",
        ShipmentStatus.unassigned));
    save(new Shipment(
        SHIPMENT_2,
        new Address("1038 N Highland Ave NE", "Atlanta", "GA", "30306"),
        "Virginia-Highland",
        new Address("299 N Highland Ave NE", "Atlanta", "GA", "30307"),
        "Inman Park",
        "11:30",
        "13:00",
        null,
        ShipmentStatus.unassigned));
  }

  @Override
  public Optional<Shipment> findById(String shipmentId) {
    return Optional.ofNullable(shipments.get(shipmentId));
  }

  @Override
  public Collection<Shipment> findAll() {
    return shipments.values().stream()
        .sorted(Comparator.comparing(Shipment::id))
        .toList();
  }

  @Override
  public Collection<Shipment> findByStatus(ShipmentStatus status) {
    return findAll().stream()
        .filter(shipment -> shipment.status() == status)
        .toList();
  }

  @Override
  public Collection<Shipment> findByDriver(UUID driverId) {
    return findAll().stream()
        .filter(shipment -> shipment.isAssignedTo(driverId))
        .toList();
  }

  @Override
  public Shipment save(Shipment shipment) {
    shipments.put(shipment.id(), shipment);
    return shipment;
  }
}
