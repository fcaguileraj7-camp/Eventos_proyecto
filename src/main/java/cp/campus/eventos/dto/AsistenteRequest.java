package cp.campus.eventos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AsistenteRequest(
        @NotBlank
        @Size(max = 100)
        String nombre,

        @NotBlank
        @Size(max = 100)
        String apellido,

        @NotBlank
        @Size(max = 20)
        String documento,

        @NotBlank
        @Email
        @Size(max = 150)
        String email,

        @Size(max = 20)
        String telefono
) {
}
