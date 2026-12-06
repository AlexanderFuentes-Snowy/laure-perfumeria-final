package com.laure.perfumeria.backend.controller;

import com.laure.perfumeria.backend.service.sunat.Contribuyente;
import com.laure.perfumeria.backend.service.sunat.SunatConsultaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sunat")
@RequiredArgsConstructor
public class SunatController {
    private final SunatConsultaService service;

    @GetMapping("/ruc/{ruc}")
    public Contribuyente consultar(@PathVariable String ruc) {
        return service.consultar(ruc);
    }
}
