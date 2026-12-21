package pl.edu.agh.to.travelagency.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.edu.agh.to.travelagency.controller.ManagementController;
import pl.edu.agh.to.travelagency.controller.SessionController;
import pl.edu.agh.to.travelagency.service.ManagementService;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RoleInterceptorTest {

    @Mock
    private ManagementService managementService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ManagementController(managementService), new SessionController())
                .addInterceptors(new RoleInterceptor(new AccessPolicy()))
                .build();
    }

    @Test
    void requestWithoutHeadersWorksAsOffice() throws Exception {
        when(managementService.getVacations()).thenReturn(List.of());

        mockMvc.perform(get("/api/vacations")).andExpect(status().isOk());
        mockMvc.perform(get("/api/session"))
                .andExpect(jsonPath("$.role").value("OFFICE"))
                .andExpect(jsonPath("$.canEdit").value(true));
    }

    @Test
    void accountingCannotEdit() throws Exception {
        mockMvc.perform(put("/api/vacations/{id}", UUID.randomUUID())
                        .header("X-User-Role", "ACCOUNTING")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
        verify(managementService, never()).updateVacation(any(), any());
    }

    @Test
    void providerCannotBrowseData() throws Exception {
        mockMvc.perform(get("/api/vacations")
                        .header("X-User-Role", "PROVIDER")
                        .header("X-Provider", "AIRLINE"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/session")
                        .header("X-User-Role", "PROVIDER")
                        .header("X-Provider", "AIRLINE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("AIRLINE"))
                .andExpect(jsonPath("$.canEdit").value(false));
    }

    @Test
    void unknownRoleIsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacations").header("X-User-Role", "ADMIN"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsUsersForSwitcher() throws Exception {
        mockMvc.perform(get("/api/session/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("OFFICE"))
                .andExpect(jsonPath("$[1].role").value("ACCOUNTING"))
                .andExpect(jsonPath("$[2].role").value("PROVIDER"));
    }
}
