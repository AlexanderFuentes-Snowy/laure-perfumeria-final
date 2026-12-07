package com.laure.perfumeria.backend.controller;

import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** Routes for the Angular client bundled with the cloud deployment. */
@Controller
public class WebController {
    @GetMapping({"/", "/catalogo", "/producto/{id}", "/nosotros", "/login", "/registro",
            "/carrito", "/confirmacion", "/perfil", "/historial", "/admin", "/admin/catalogo",
            "/admin/usuarios", "/admin/pedidos"})
    public String index() {
        return "forward:/index.html";
    }

    @GetMapping("/api/health")
    @ResponseBody
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
