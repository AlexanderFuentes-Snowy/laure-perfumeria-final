package com.laure.perfumeria.backend.controller;
import com.laure.perfumeria.backend.service.sunat.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/reniec")
@RequiredArgsConstructor
public class ReniecController {
    private final SunatConsultaService service;
    @GetMapping("/dni/{dni}")
    public PersonaDni consultar(@PathVariable String dni) { return service.consultarDni(dni); }
}
