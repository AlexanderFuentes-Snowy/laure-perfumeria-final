package com.laure.perfumeria.backend.service.sunat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class DniConsultaServiceTest {
    private MockRestServiceServer server;
    private SunatConsultaService service;
    private static final String DNI = "72747294";
    @BeforeEach void preparar() {
        var builder = RestClient.builder().baseUrl("https://api.decolecta.com");
        server = MockRestServiceServer.bindTo(builder).build();
        service = new SunatConsultaService(builder.build(), "token-de-prueba");
    }
    @Test void consultaYNormalizaDatosSimulados() {
        server.expect(requestTo("https://api.decolecta.com/v1/reniec/dni?numero=" + DNI))
            .andExpect(header("Authorization", "Bearer token-de-prueba"))
            .andRespond(withSuccess("{\"document_number\":\"" + DNI + "\",\"first_name\":\" EJEMPLO SIMULADO \",\"first_last_name\":\"APELLIDO\",\"second_last_name\":\"PRUEBA\",\"condicion\":\"HABIDO\"}", MediaType.APPLICATION_JSON));
        var result = service.consultarDni(DNI);
        assertEquals(DNI, result.dni());
        assertEquals("EJEMPLO SIMULADO", result.nombres());
        assertEquals("EJEMPLO SIMULADO APELLIDO PRUEBA", result.nombreCompleto());
        server.verify();
    }
    @ParameterizedTest @ValueSource(strings = {"", "7274729", "1072747294x", "727472940", "../etc/passw"})
    void rechazaRucInvalidoSinConsultar(String ruc) {
        assertThrows(IllegalArgumentException.class, () -> service.consultarDni(ruc));
        server.verify();
    }
    @Test void rechazaNulo() { assertThrows(IllegalArgumentException.class, () -> service.consultarDni(null)); }
    @Test void informaTokenAusente() {
        var ex = assertThrows(ResponseStatusException.class,
            () -> new SunatConsultaService(RestClient.create(), "").consultarDni(DNI));
        assertEquals(503, ex.getStatusCode().value());
    }
    @Test void informaRucNoEncontrado() {
        server.expect(anything()).andRespond(withStatus(HttpStatus.NOT_FOUND));
        var ex = assertThrows(ResponseStatusException.class, () -> service.consultarDni(DNI));
        assertEquals(404, ex.getStatusCode().value());
    }
    @ParameterizedTest @ValueSource(ints = {401, 429, 500})
    void noExponeErroresNiCredencialesDelProveedor(int status) {
        server.expect(anything()).andRespond(withStatus(HttpStatus.valueOf(status)).body("token-secreto"));
        var ex = assertThrows(ResponseStatusException.class, () -> service.consultarDni(DNI));
        assertEquals(503, ex.getStatusCode().value());
        assertFalse(ex.getMessage().contains("token-secreto"));
    }
    @ParameterizedTest @ValueSource(strings = {"{}", "{\"document_number\":\"99999999999\",\"first_name\":\"OTRO\"}", "{\"document_number\":\"72747294\",\"first_name\":\"\"}"})
    void rechazaRespuestaIncompletaODistinta(String json) {
        server.expect(anything()).andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
        var ex = assertThrows(ResponseStatusException.class, () -> service.consultarDni(DNI));
        assertEquals(502, ex.getStatusCode().value());
    }
    @Test void manejaFalloDeRed() {
        server.expect(anything()).andRespond(withException(new java.io.IOException("timeout")));
        var ex = assertThrows(ResponseStatusException.class, () -> service.consultarDni(DNI));
        assertEquals(503, ex.getStatusCode().value());
    }
}
