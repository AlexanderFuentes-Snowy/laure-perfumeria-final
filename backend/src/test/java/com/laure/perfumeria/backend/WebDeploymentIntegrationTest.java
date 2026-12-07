package com.laure.perfumeria.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class WebDeploymentIntegrationTest {
    @Autowired MockMvc mvc;

    @Test void healthIsPublic() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test void directNavigationLoadsAngular() throws Exception {
        mvc.perform(get("/admin/pedidos")).andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test void apiRemainsProtected() throws Exception {
        mvc.perform(get("/api/usuarios")).andExpect(status().isForbidden());
        mvc.perform(get("/api/atencion/solicitudes")).andExpect(status().isForbidden());
    }
}
