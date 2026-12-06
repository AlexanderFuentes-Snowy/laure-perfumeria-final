package com.laure.perfumeria.backend.atencion;
import com.laure.perfumeria.backend.repository.SolicitudAtencionRepository;
import com.laure.perfumeria.backend.security.JwtService;
import com.laure.perfumeria.backend.model.clientes.Cliente;
import com.laure.perfumeria.backend.model.usuarios.Usuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @Transactional
class SolicitudAtencionIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired SolicitudAtencionRepository repository;
    @Autowired EntityManager em;
    @Autowired JwtService jwt;
    String body(String tipo) {
        return "{\"tipo\":\"" + tipo + "\",\"correo\":\"PRUEBA@example.test\",\"nombre\":\"Persona de prueba\",\"documento\":\"DEMO-123\",\"comentario\":\"Solicitud de prueba transaccional\",\"solucionSolicitada\":\"Solicito revisión del producto\"}";
    }
    @ParameterizedTest @ValueSource(strings={"AYUDA","ENVIO","CAMBIO","RECLAMO"})
    void registraCadaTipoEnMysqlYSoloDevuelveConfirmacion(String tipo) throws Exception {
        long before=repository.count();
        String response=mvc.perform(post("/api/atencion/solicitudes").contentType("application/json").content(body(tipo)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.codigo").isNotEmpty())
            .andExpect(jsonPath("$.estado").value("PENDIENTE"))
            .andExpect(jsonPath("$.correo").doesNotExist()).andReturn().getResponse().getContentAsString();
        em.flush(); em.clear();
        assertEquals(before+1,repository.count());
        var saved=repository.findAll().stream().filter(s->response.contains(s.getCodigo())).findFirst().orElseThrow();
        assertEquals(tipo,saved.getTipo().name());
        assertEquals("prueba@example.test",saved.getCorreo());
        assertEquals("Solicitud de prueba transaccional",saved.getComentario());
        assertNotNull(saved.getFechaRegistro());
    }
    @Test void rechazaCorreoInvalidoSinGuardar() throws Exception {
        long before=repository.count();
        mvc.perform(post("/api/atencion/solicitudes").contentType("application/json").content(body("AYUDA").replace("PRUEBA@example.test","no-es-correo"))).andExpect(status().isBadRequest());
        assertEquals(before,repository.count());
    }
    @Test void rechazaComentarioSoloEspacios() throws Exception {
        mvc.perform(post("/api/atencion/solicitudes").contentType("application/json").content(body("AYUDA").replace("Solicitud de prueba transaccional","            "))).andExpect(status().isBadRequest());
    }
    @Test void rechazaReclamacionSinIdentificacion() throws Exception {
        long before=repository.count();
        mvc.perform(post("/api/atencion/solicitudes").contentType("application/json").content(body("RECLAMO").replace("Persona de prueba",""))).andExpect(status().isBadRequest());
        assertEquals(before,repository.count());
    }
    @Test void rechazaComentarioExcesivo() throws Exception {
        mvc.perform(post("/api/atencion/solicitudes").contentType("application/json").content(body("AYUDA").replace("Solicitud de prueba transaccional","x".repeat(4001)))).andExpect(status().isBadRequest());
    }
    @Test void noPermiteListadoAnonimo() throws Exception {
        mvc.perform(get("/api/atencion/solicitudes")).andExpect(status().isForbidden());
    }
    @Test void noPermiteListadoAComprador() throws Exception {
        Cliente c=new Cliente(); c.setIdCliente(1L); c.setCorreo("test@example.test");
        mvc.perform(get("/api/atencion/solicitudes").header("Authorization","Bearer "+jwt.generarToken(c))).andExpect(status().isForbidden());
    }
    @Test void administradorPuedeConsultarListado() throws Exception {
        Usuario u=new Usuario(); u.setIdUsuario(1L); u.setCorreo("test-admin@example.test"); u.setRol("ADMIN");
        mvc.perform(get("/api/atencion/solicitudes").header("Authorization","Bearer "+jwt.generarToken(u))).andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray());
    }
}
