package cp.campus.eventos.dto;

public record AsistenteResponse(
        Long id,
        String nombre,
        String apellido,
        String documento,
        String email,
        String telefono
) {
}
