package com.laure.perfumeria.backend.model.atencion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
@Entity
@Table(name = "solicitudes_atencion")
@Getter @Setter
public class SolicitudAtencion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=36)
    private String codigo;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private TipoSolicitud tipo;
    @Column(nullable=false, length=254)
    private String correo;
    @Column(length=150) private String nombre;
    @Column(length=20) private String documento;
    @Column(length=30) private String telefono;
    @Column(length=60) private String pedido;
    @Column(nullable=false, length=4000) private String comentario;
    @Column(length=2000) private String solucionSolicitada;
    @Column(nullable=false, length=20) private String estado;
    @Column(nullable=false) private LocalDateTime fechaRegistro;
}
