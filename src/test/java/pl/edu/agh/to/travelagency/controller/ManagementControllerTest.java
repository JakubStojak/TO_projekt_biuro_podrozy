package pl.edu.agh.to.travelagency.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.edu.agh.to.travelagency.dto.VacationDto;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.service.ManagementService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ManagementControllerTest {

    @Mock
    private ManagementService managementService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ManagementController(managementService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void createsVacation() throws Exception {
        UUID id = UUID.randomUUID();
        when(managementService.createVacation(any())).thenReturn(new VacationDto(id, VacationType.CRUISE_SHIP,
                "Rejs", "Genua", LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 8), new BigDecimal("1000.00"), null));

        mockMvc.perform(post("/api/vacations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"CRUISE_SHIP","offeringName":"Rejs","location":"Genua",
                                 "startDate":"2027-08-01","endDate":"2027-08-08"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.type").value("CRUISE_SHIP"));
    }

    @Test
    void returnsConflictWithMessage() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new IllegalStateException("Wypoczynek jest użyty w umowie")).when(managementService).deleteVacation(id);

        mockMvc.perform(delete("/api/vacations/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Wypoczynek jest użyty w umowie"));
    }

    @Test
    void returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(managementService.updateClient(any(), any())).thenThrow(new NoSuchElementException("Nie znaleziono klienta"));

        mockMvc.perform(put("/api/clients/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"x@y.pl\"}"))
                .andExpect(status().isNotFound());
    }
}
