package com.laure.perfumeria.backend.service.facturas;

import com.laure.perfumeria.backend.model.ventas.Venta;
import com.laure.perfumeria.backend.repository.*;
import com.laure.perfumeria.backend.service.sunat.*;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FacturaPdfServiceTest {
    VentaRepository ventas = mock(VentaRepository.class);
    DetalleVentaRepository detalles = mock(DetalleVentaRepository.class);
    SunatConsultaService sunat = mock(SunatConsultaService.class);
    FacturaPdfService service = new FacturaPdfService(sunat, ventas, detalles);

    Venta preparar() {
        Venta venta = mock(Venta.class, RETURNS_DEEP_STUBS);
        when(ventas.findById(1L)).thenReturn(Optional.of(venta));
        when(venta.getPedido().getCliente().getCorreo()).thenReturn("cliente@example.test");
        when(venta.getPedido().getCliente().getNombres()).thenReturn("CLIENTE");
        when(venta.getPedido().getCliente().getApellidos()).thenReturn("SIMULADO");
        when(venta.getEstado()).thenReturn("REGISTRADA");
        when(venta.getIdVenta()).thenReturn(1L);
        when(venta.getFechaVenta()).thenReturn(LocalDateTime.of(2026,12,2,10,0));
        when(venta.getPedido().getSubtotal()).thenReturn(new BigDecimal("100"));
        when(venta.getPedido().getCostoEnvio()).thenReturn(BigDecimal.ZERO);
        when(venta.getPedido().getTotal()).thenReturn(new BigDecimal("100"));
        when(detalles.findByVenta_IdVentaOrderByIdDetalleVentaAsc(1L)).thenReturn(List.of());
        return venta;
    }
    @Test void impideDescargaAjenaAntesDeConsultarRuc() {
        preparar();
        assertThrows(AccessDeniedException.class, () -> service.generar(1L,"otro@example.test",false,"10727472946"));
        verifyNoInteractions(sunat);
    }
    @Test void rechazaVentaAnuladaAntesDeConsultar() {
        var venta = preparar(); when(venta.getEstado()).thenReturn("ANULADA");
        assertThrows(IllegalArgumentException.class, () -> service.generar(1L,"cliente@example.test",false,"10727472946"));
        verifyNoInteractions(sunat);
    }
    @Test void incluyeDatosConsultadosYAdvertenciaEnPdf() throws Exception {
        preparar();
        when(sunat.consultar("10727472946")).thenReturn(new Contribuyente("10727472946","EJEMPLO SIMULADO","DIRECCION FICTICIA","ACTIVO","HABIDO"));
        byte[] pdf = service.generar(1L,"cliente@example.test",false,"10727472946");
        try (PdfReader reader = new PdfReader(pdf)) {
            String text = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(text.contains("EJEMPLO SIMULADO"));
            assertTrue(text.contains("10727472946"));
            assertTrue(text.contains("No constituye"));
        }
        java.nio.file.Files.write(java.nio.file.Path.of("target/boleta-ejemplo-simulado.pdf"),pdf);
    }
    @Test void permiteDescargaSinRucSinConsultarProveedor() {
        preparar();
        assertTrue(service.generar(1L,"cliente@example.test",false).length > 0);
        verifyNoInteractions(sunat);
    }
    @Test void permiteAdministrador() {
        preparar(); assertTrue(service.generar(1L,"admin@example.test",true).length > 0);
    }
    @Test void incluyeDniConsultadoEnPdf() throws Exception {
        preparar();
        when(sunat.consultarDni("72747294")).thenReturn(new PersonaDni("72747294", "PERSONA", "DE", "PRUEBA", "PERSONA DE PRUEBA"));
        byte[] pdf = service.generar(1L,"cliente@example.test",false,null,"72747294");
        try (PdfReader reader = new PdfReader(pdf)) {
            String text = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(text.contains("72747294"));
            assertTrue(text.contains("PERSONA DE PRUEBA"));
        }
        verify(sunat).consultarDni("72747294");
        verify(sunat, never()).consultar(anyString());
    }
    @Test void impideConsultaDniEnVentaAjena() {
        preparar();
        assertThrows(AccessDeniedException.class, () -> service.generar(1L,"otro@example.test",false,null,"72747294"));
        verifyNoInteractions(sunat);
    }
    @Test void rechazaDosDocumentosAntesDeConsultar() {
        preparar();
        assertThrows(IllegalArgumentException.class, () -> service.generar(1L,"cliente@example.test",false,"10727472946","72747294"));
        verifyNoInteractions(sunat);
    }
}

