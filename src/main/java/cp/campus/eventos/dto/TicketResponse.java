package cp.campus.eventos.dto;

import cp.campus.eventos.entity.EstadoTicket;
import cp.campus.eventos.entity.TipoTicket;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketResponse(
        Long id,
        String codigo,
        TipoTicket tipo,
        BigDecimal precio,
        LocalDateTime fechaCompra,
        EstadoTicket estado,
        Long eventoId,
        String eventoNombre,
        Long asistenteId,
        String asistenteNombre
) {
}
