package com.laure.perfumeria.backend.service.atencion;
import com.laure.perfumeria.backend.model.atencion.*;
import com.laure.perfumeria.backend.repository.SolicitudAtencionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;
@Service @RequiredArgsConstructor
public class SolicitudAtencionService {
    private final SolicitudAtencionRepository repository;
    @Transactional
    public SolicitudAtencion registrar(SolicitudRequest request) {
        if (request.tipo() == null || limpio(request.correo()).isBlank() || limpio(request.comentario()).length() < 10) {
            throw new IllegalArgumentException("Indica un correo válido y un comentario de al menos 10 caracteres.");
        }
        if (request.tipo() == TipoSolicitud.RECLAMO &&
            (limpio(request.nombre()).isBlank() || limpio(request.documento()).isBlank() || limpio(request.solucionSolicitada()).length() < 10)) {
            throw new IllegalArgumentException("Para registrar la reclamación, indica tu nombre, documento y la solución solicitada (mínimo 10 caracteres).");
        }
        SolicitudAtencion solicitud = new SolicitudAtencion();
        solicitud.setCodigo(UUID.randomUUID().toString());
        solicitud.setTipo(request.tipo());
        solicitud.setCorreo(limpio(request.correo()).toLowerCase(Locale.ROOT));
        solicitud.setNombre(limpio(request.nombre()));
        solicitud.setDocumento(limpio(request.documento()));
        solicitud.setTelefono(limpio(request.telefono()));
        solicitud.setPedido(limpio(request.pedido()));
        solicitud.setComentario(limpio(request.comentario()));
        solicitud.setSolucionSolicitada(request.tipo() == TipoSolicitud.RECLAMO ? limpio(request.solucionSolicitada()) : "");
        solicitud.setEstado("PENDIENTE");
        solicitud.setFechaRegistro(LocalDateTime.now());
        return repository.save(solicitud);
    }
    private String limpio(String valor) { return valor == null ? "" : valor.trim(); }
}
