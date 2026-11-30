package cp.campus.eventos.dto;

import cp.campus.eventos.entity.TipoTicket;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TicketRequest(
        @NotNull
        @Positive
        Long eventoId,

        @NotNull
        @Positive
        Long asistenteId,

        @NotNull
        TipoTicket tipo
) {
}
