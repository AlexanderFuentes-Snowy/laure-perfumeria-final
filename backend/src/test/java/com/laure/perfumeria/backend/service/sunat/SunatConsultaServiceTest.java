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

class SunatConsultaServiceTest {
    private MockRestServiceServer server;
    private SunatConsultaService service;
    private static final String RUC = "10727472946";
    @BeforeEach void preparar() {
        var builder = RestClient.builder().baseUrl("https://api.decolecta.com");
        server = MockRestServiceServer.bindTo(builder).build();
        service = new SunatConsultaService(builder.build(), "token-de-prueba");
    }
    @Test void consultaYNormalizaDatosSimulados() {
        server.expect(requestTo("https://api.decolecta.com/v1/sunat/ruc?numero=" + RUC))
            .andExpect(header("Authorization", "Bearer token-de-prueba"))
            .andRespond(withSuccess("{\"numero_documento\":\"" + RUC + "\",\"razon_social\":\" EJEMPLO SIMULADO \",\"direccion\":\"DIRECCION FICTICIA\",\"estado\":\"ACTIVO\",\"condicion\":\"HABIDO\"}", MediaType.APPLICATION_JSON));
        var result = service.consultar(RUC);
        assertEquals(RUC, result.ruc());
        assertEquals("EJEMPLO SIMULADO", result.razonSocial());
        assertEquals("DIRECCION FICTICIA", result.direccion());
        server.verify();
    }
    @ParameterizedTest @ValueSource(strings = {"", "72747294", "1072747294x", "107274729460", "../etc/passw"})
    void rechazaRucInvalidoSinConsultar(String ruc) {
        assertThrows(IllegalArgumentException.class, () -> service.consultar(ruc));
        server.verify();
    }
    @Test void rechazaNulo() { assertThrows(IllegalArgumentException.class, () -> service.consultar(null)); }
    @Test void rechazaDigitoVerificadorIncorrectoAntesDeConsultar() {
        assertThrows(IllegalArgumentException.class, () -> service.consultar("10727472945"));
        server.verify();
    }
    @Test void informaTokenAusente() {
        var ex = assertThrows(ResponseStatusException.class,
            () -> new SunatConsultaService(RestClient.create(), "").consultar(RUC));
        assertEquals(503, ex.getStatusCode().value());
    }
    @Test void informaRucNoEncontrado() {
        server.expect(anything()).andRespond(withStatus(HttpStatus.NOT_FOUND));
        var ex = assertThrows(ResponseStatusException.class, () -> service.consultar(RUC));
        assertEquals(404, ex.getStatusCode().value());
    }
    @ParameterizedTest @ValueSource(ints = {401, 429, 500})
    void noExponeErroresNiCredencialesDelProveedor(int status) {
        server.expect(anything()).andRespond(withStatus(HttpStatus.valueOf(status)).body("token-secreto"));
        var ex = assertThrows(ResponseStatusException.class, () -> service.consultar(RUC));
        assertEquals(503, ex.getStatusCode().value());
        assertFalse(ex.getMessage().contains("token-secreto"));
    }
    @ParameterizedTest @ValueSource(strings = {"{}", "{\"numero_documento\":\"99999999999\",\"razon_social\":\"OTRO\"}", "{\"numero_documento\":\"10727472946\",\"razon_social\":\"\"}"})
    void rechazaRespuestaIncompletaODistinta(String json) {
        server.expect(anything()).andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
        var ex = assertThrows(ResponseStatusException.class, () -> service.consultar(RUC));
        assertEquals(502, ex.getStatusCode().value());
    }
    @Test void manejaFalloDeRed() {
        server.expect(anything()).andRespond(withException(new java.io.IOException("timeout")));
        var ex = assertThrows(ResponseStatusException.class, () -> service.consultar(RUC));
        assertEquals(503, ex.getStatusCode().value());
    }
}
