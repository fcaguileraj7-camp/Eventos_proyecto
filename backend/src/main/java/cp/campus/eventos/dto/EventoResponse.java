package cp.campus.eventos.dto;

import cp.campus.eventos.entity.EstadoEvento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventoResponse(
        Long id,
        String nombre,
        String descripcion,
        String lugar,
        LocalDateTime fechaHora,
        Integer aforo,
        BigDecimal precioGeneral,
        BigDecimal precioVip,
        EstadoEvento estado
) {
}
