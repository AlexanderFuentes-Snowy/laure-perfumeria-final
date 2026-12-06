package com.laure.perfumeria.backend.model.atencion;
import jakarta.validation.constraints.*;
public record SolicitudRequest(
    @NotNull TipoSolicitud tipo,
    @NotBlank @Email @Size(max=254) String correo,
    @Size(max=150) String nombre,
    @Size(max=20) String documento,
    @Size(max=30) String telefono,
    @Size(max=60) String pedido,
    @NotBlank @Size(min=10, max=4000) String comentario,
    @Size(max=2000) String solucionSolicitada
) {}
