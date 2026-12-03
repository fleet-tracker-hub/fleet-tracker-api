package hub.fleettracker.shipment;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import hub.fleettracker.shipment.security.DemoUsers;
import hub.fleettracker.shipment.repository.InMemoryShipmentRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class Fl1AssignmentAcceptanceTest {

  private static final UUID VIEWER_SAM = UUID.fromString("00000000-0000-4000-a000-000000000004");

  @Autowired
  MockMvc mockMvc;

  @Autowired
  InMemoryShipmentRepository repository;

  @BeforeEach
  void resetSeed() {
    repository.reset();
  }

  @Test
  void managerAssigns_assignedDriverCanAct_secondDriverForbidden() throws Exception {
    mockMvc.perform(get("/v1/shipments")
            .param("status", "unassigned")
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.MANAGER_ALEX)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[0].id").value(InMemoryShipmentRepository.SHIPMENT_1))
        .andExpect(jsonPath("$.items[0].pickupArea").value("Midtown"));

    mockMvc.perform(get("/v1/drivers")
            .param("available", "true")
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.MANAGER_ALEX)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[0].name").value("Avery Chen"));

    mockMvc.perform(get("/v1/vehicles")
            .param("available", "true")
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.MANAGER_ALEX)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[0].id").value(InMemoryShipmentRepository.VEHICLE_VAN_18));

    String assignBody = """
        {
          "driverId": "%s",
          "vehicleId": "%s",
          "notes": "Customer prefers rear alley"
        }
        """.formatted(DemoUsers.DRIVER_AVERY, InMemoryShipmentRepository.VEHICLE_VAN_18);

    mockMvc.perform(post("/v1/shipments/{id}/assignment", InMemoryShipmentRepository.SHIPMENT_1)
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.MANAGER_ALEX))
            .contentType(MediaType.APPLICATION_JSON)
            .content(assignBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("assigned"))
        .andExpect(jsonPath("$.assignedDriverId").value(DemoUsers.DRIVER_AVERY.toString()))
        .andExpect(jsonPath("$.assignment.driverId").value(DemoUsers.DRIVER_AVERY.toString()))
        .andExpect(jsonPath("$.queue.items[0].id").value(InMemoryShipmentRepository.SHIPMENT_1));

    mockMvc.perform(post("/v1/shipments/{id}/assignment", InMemoryShipmentRepository.SHIPMENT_1)
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.MANAGER_ALEX))
            .contentType(MediaType.APPLICATION_JSON)
            .content(assignBody))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.reasonCode").value("ALREADY_ASSIGNED"));

    mockMvc.perform(get("/v1/shipments")
            .param("status", "assigned")
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.MANAGER_ALEX)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[0].id").value(InMemoryShipmentRepository.SHIPMENT_1));

    mockMvc.perform(get("/v1/shipments/{id}", InMemoryShipmentRepository.SHIPMENT_1)
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.DRIVER_AVERY)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.assignment.driverId").value(DemoUsers.DRIVER_AVERY.toString()));

    mockMvc.perform(get("/v1/shipments/{id}", InMemoryShipmentRepository.SHIPMENT_1)
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.DRIVER_JORDAN)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.reasonCode").value("NOT_ASSIGNED_DRIVER"))
        .andExpect(jsonPath("$.callerUserId").value(DemoUsers.DRIVER_JORDAN.toString()))
        .andExpect(jsonPath("$.assignedDriverId").value(DemoUsers.DRIVER_AVERY.toString()))
        .andExpect(jsonPath("$.callerRoles[0]").value("driver"));

    mockMvc.perform(get("/v1/shipments/{id}", InMemoryShipmentRepository.SHIPMENT_1)
            .header(HttpHeaders.AUTHORIZATION, bearer(VIEWER_SAM)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.reasonCode").value("FORBIDDEN_ROLE"));

    mockMvc.perform(post("/v1/shipments/{id}/delivery-actions/en-route", InMemoryShipmentRepository.SHIPMENT_1)
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.DRIVER_JORDAN)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.reasonCode").value("NOT_ASSIGNED_DRIVER"));

    mockMvc.perform(post("/v1/shipments/{id}/delivery-actions/en-route", InMemoryShipmentRepository.SHIPMENT_1)
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.DRIVER_AVERY)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("en_route"));

    mockMvc.perform(get("/v1/drivers/me/queue")
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.DRIVER_AVERY)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.driverId").value(DemoUsers.DRIVER_AVERY.toString()))
        .andExpect(jsonPath("$.items[0].id").value(InMemoryShipmentRepository.SHIPMENT_1));

    mockMvc.perform(get("/v1/drivers/me/queue")
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.MANAGER_ALEX)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.reasonCode").value("DRIVER_REQUIRED"));
  }

  @Test
  void enRouteFromUnassignedIsConflict() throws Exception {
    mockMvc.perform(post("/v1/shipments/{id}/delivery-actions/en-route", InMemoryShipmentRepository.SHIPMENT_1)
            .header(HttpHeaders.AUTHORIZATION, bearer(DemoUsers.MANAGER_ALEX)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.reasonCode").value("INVALID_STATUS_TRANSITION"));
  }

  private static String bearer(UUID userId) {
    return "Bearer " + userId;
  }
}
