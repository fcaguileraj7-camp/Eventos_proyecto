package cp.campus.eventos.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "eventos")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Evento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, length = 150)
    private String lugar;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false)
    private Integer aforo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal precioGeneral;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal precioVip;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEvento estado;

    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Ticket> tickets = new ArrayList<>();

    public Evento(String nombre, String descripcion, String lugar, LocalDateTime fechaHora,
                  Integer aforo, BigDecimal precioGeneral, BigDecimal precioVip) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.lugar = lugar;
        this.fechaHora = fechaHora;
        this.aforo = aforo;
        this.precioGeneral = precioGeneral;
        this.precioVip = precioVip;
        this.estado = EstadoEvento.ACTIVO;
    }

    public List<Ticket> getTickets(){
        return Collections.unmodifiableList(tickets);
    }

    public Ticket venderTicket(Asistente asistente, TipoTicket tipo){
        if(estado != EstadoEvento.ACTIVO){
            throw new IllegalStateException("Solo se venden tickets de eventos activos");
        }

        if(cuposDisponibles() <= 0){
            throw new IllegalStateException("El evento no tiene cupos disponibles");
        }

        Ticket ticket = new Ticket(this, asistente, tipo);

        tickets.add(ticket);
        return ticket;
    }

    public BigDecimal precioPara(TipoTicket tipo){
        return tipo == TipoTicket.VIP ? precioVip : precioGeneral;
    }

    public int cuposDisponibles(){
        long ocupados = tickets.stream()
                .filter(t -> t.getEstado() != EstadoTicket.CANCELADO)
                .count();

        return aforo - (int) ocupados;
    }
}
