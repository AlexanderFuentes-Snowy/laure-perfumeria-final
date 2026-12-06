package com.laure.perfumeria.backend.service.sunat;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

/** Consulta datos públicos de SUNAT mediante Decolecta; no emite comprobantes. */
@Service
public class SunatConsultaService {
    private final RestClient client;
    private final String token;

    @org.springframework.beans.factory.annotation.Autowired
    public SunatConsultaService(@Value("${app.sunat.token:}") String token) {
        this(crearCliente(), token);
    }

    SunatConsultaService(RestClient client, String token) {
        this.client = client;
        this.token = token;
    }

    private static RestClient crearCliente() {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(10));
        return RestClient.builder().baseUrl("https://api.decolecta.com")
                .requestFactory(factory).build();
    }

    public Contribuyente consultar(String ruc) {
        if (ruc == null || !ruc.matches("[0-9]{11}")) {
            throw new IllegalArgumentException("El RUC debe contener exactamente 11 dígitos.");
        }
        if (!digitoVerificadorValido(ruc)) {
            throw new IllegalArgumentException("El dígito verificador del RUC no es válido.");
        }
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "La consulta RUC no está configurada. Contacta al administrador.");
        }
        try {
            Map<?, ?> data = client.get().uri("/v1/sunat/ruc?numero={ruc}", ruc)
                    .header("Authorization", "Bearer " + token)
                    .header("Accept", "application/json")
                    .retrieve().body(Map.class);
            if (data == null || !ruc.equals(texto(data, "numero_documento"))
                    || texto(data, "razon_social").isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "El proveedor devolvió datos incompletos o un RUC distinto.");
            }
            return new Contribuyente(ruc, texto(data, "razon_social"), texto(data, "direccion"),
                    texto(data, "estado"), texto(data, "condicion"));
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el RUC consultado.");
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "La consulta RUC no está disponible. Inténtalo más tarde.");
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo conectar con el proveedor de consulta RUC.");
        }
    }

    public PersonaDni consultarDni(String dni) {
        if (dni == null || !dni.matches("[0-9]{8}")) {
            throw new IllegalArgumentException("El DNI debe contener exactamente 8 dígitos.");
        }
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "La consulta DNI no está configurada. Contacta al administrador.");
        }
        try {
            Map<?, ?> data = client.get().uri("/v1/reniec/dni?numero={dni}", dni)
                .header("Authorization", "Bearer " + token).header("Accept", "application/json")
                .retrieve().body(Map.class);
            if (data == null || !dni.equals(texto(data, "document_number"))
                    || texto(data, "first_name").isBlank() || texto(data, "first_last_name").isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "El proveedor devolvió datos incompletos o un DNI distinto.");
            }
            String nombres = texto(data, "first_name");
            String paterno = texto(data, "first_last_name");
            String materno = texto(data, "second_last_name");
            return new PersonaDni(dni, nombres, paterno, materno, (nombres + " " + paterno + " " + materno).trim());
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el DNI consultado.");
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "La consulta DNI no está disponible. Revisa el acceso del proveedor o intenta más tarde.");
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo conectar con el proveedor de consulta DNI.");
        }
    }

    private static boolean digitoVerificadorValido(String ruc) {
        int[] pesos = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
        int suma = 0;
        for (int i = 0; i < pesos.length; i++) suma += (ruc.charAt(i) - '0') * pesos[i];
        return (11 - suma % 11) % 10 == ruc.charAt(10) - '0';
    }

    private static String texto(Map<?, ?> data, String key) {
        Object value = data.get(key);
        return value instanceof String ? ((String) value).strip() : "";
    }
}
