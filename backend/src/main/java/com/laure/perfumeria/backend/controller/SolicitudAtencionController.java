package com.laure.perfumeria.backend.controller;
import com.laure.perfumeria.backend.model.atencion.*;
import com.laure.perfumeria.backend.repository.SolicitudAtencionRepository;
import com.laure.perfumeria.backend.service.atencion.SolicitudAtencionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.*;
import java.time.LocalDateTime;
@RestController @RequestMapping("/api/atencion/solicitudes") @RequiredArgsConstructor
public class SolicitudAtencionController {
    private final SolicitudAtencionService service;
    private final SolicitudAtencionRepository repository;
    public record Confirmacion(String codigo, String estado, LocalDateTime fechaRegistro) {}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Confirmacion registrar(@Valid @RequestBody SolicitudRequest request) {
        var saved = service.registrar(request);
        return new Confirmacion(saved.getCodigo(), saved.getEstado(), saved.getFechaRegistro());
    }
    @GetMapping @PreAuthorize("hasRole('ADMIN')")
    public Page<SolicitudAtencion> listar(@RequestParam(defaultValue="0") int pagina) {
        return repository.findAll(PageRequest.of(Math.max(0,pagina), 20, Sort.by("fechaRegistro").descending()));
    }
}
