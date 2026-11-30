package cp.campus.eventos.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventoRequest(
        @NotBlank
        @Size(max = 150)
        String nombre,

        @Size(max = 500)
        String descripcion,

        @NotBlank
        @Size(max = 150)
        String lugar,

        @NotNull
        @Future
        LocalDateTime fechaHora,

        @NotNull
        @Positive
        @Max(100000)
        Integer aforo,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal precioGeneral,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal precioVip
) {
}
