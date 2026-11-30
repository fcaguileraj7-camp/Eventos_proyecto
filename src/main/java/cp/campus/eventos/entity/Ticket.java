package cp.campus.eventos.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tickets")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 36)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoTicket tipo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private LocalDateTime fechaCompra;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoTicket estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asistente_id", nullable = false)
    private Asistente asistente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public void asignarComprador(Usuario comprador) {
        if (comprador == null || usuario != null) {
            throw new IllegalStateException("El ticket debe tener un solo comprador");
        }
        usuario = comprador;
    }

    Ticket(Evento evento, Asistente asistente, TipoTicket tipo) {
        if(evento == null || asistente == null){
            throw new IllegalArgumentException("El evento y el asistente son obligatorios");
        }

        if(tipo == null){
            throw new IllegalArgumentException("El tipo de ticket es obligatorio");
        }

        this.evento = evento;
        this.asistente = asistente;
        this.tipo = tipo;
        this.precio = evento.precioPara(tipo);
        this.codigo = UUID.randomUUID().toString();
        this.fechaCompra = LocalDateTime.now();
        this.estado = EstadoTicket.ACTIVO;
    }
}
