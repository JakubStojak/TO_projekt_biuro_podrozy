package pl.edu.agh.to.travelagency.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.edu.agh.to.travelagency.dto.ContractDetailsDto;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.service.ContractManagementService;
import pl.edu.agh.to.travelagency.service.ContractOrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ContractControllerTest {

    @Mock private ContractManagementService contractService;
    @Mock private ContractOrderService orderService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ContractController(contractService, orderService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void ordersServiceAndReturnsDetails() throws Exception {
        UUID id = UUID.randomUUID();
        ContractDetailsDto details = new ContractDetailsDto(id, "UM/1", VacationType.CRUISE_SHIP, "Rejs", "Genua",
                LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 8), "Jan Kowalski", "SunTravel", List.of("Jan Kowalski"),
                "ACTIVE", List.of(), new BigDecimal("5000.00"), new BigDecimal("250.00"), new BigDecimal("1000.00"),
                new BigDecimal("250.00"), new BigDecimal("750.00"), new BigDecimal("5000.00"), BigDecimal.ZERO, "UNPAID");
        when(orderService.orderService(eq(id), any())).thenReturn(details);

        mockMvc.perform(post("/api/contracts/{id}/services", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serviceId\":\"" + UUID.randomUUID() + "\",\"quantity\":1,\"serviceDate\":\"2027-08-02\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contractNumber").value("UM/1"));
    }

    @Test
    void removingLastDynamicServiceIsConflict() throws Exception {
        UUID id = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        when(orderService.cancelService(id, itemId))
                .thenThrow(new IllegalStateException("Dynamic packaging vacation requires at least one ordered service"));

        mockMvc.perform(delete("/api/contracts/{id}/services/{itemId}", id, itemId))
                .andExpect(status().isConflict());
    }
}
