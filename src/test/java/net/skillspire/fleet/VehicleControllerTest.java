package net.skillspire.fleet;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// Spring Boot 3.5 package. The Week 9 lesson uses Spring Boot 4, where WebMvcTest moved to
// org.springframework.boot.webmvc.test.autoconfigure. That import does not compile here.
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Given: the imports, the annotations and the two fields.
// @WebMvcTest loads Spring MVC and VehicleController only: no service, repository, database or seeder.
// MockMvc sends a simulated request, with no server running. @MockitoBean puts a mock
// VehicleService into the test context, and Spring passes it to the controller's constructor.
@WebMvcTest(VehicleController.class)
class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleService service;

    // TODO 4a done. Known ID: status 200 and the Volvo JSON.
    @Test
    void knownIdReturns200AndJson() throws Exception {
        when(service.findById("T-301"))
                .thenReturn(new VehicleSummary("T-301", "Volvo", 2020, 200));

        mockMvc.perform(get("/vehicles/T-301"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("T-301"))
                .andExpect(jsonPath("$.brand").value("Volvo"));
    }

    // TODO 4b done. Unknown ID: the service returns null, the controller answers 404.
    @Test
    void unknownIdReturns404() throws Exception {
        when(service.findById("X-999")).thenReturn(null);

        mockMvc.perform(get("/vehicles/X-999"))
                .andExpect(status().isNotFound());
    }
}
