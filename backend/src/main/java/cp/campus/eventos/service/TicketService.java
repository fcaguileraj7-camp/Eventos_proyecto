package cp.campus.eventos.service;

import cp.campus.eventos.repository.AsistenteRepository;
import cp.campus.eventos.dto.TicketRequest;
import cp.campus.eventos.dto.TicketResponse;
import cp.campus.eventos.entity.Asistente;
import cp.campus.eventos.entity.Ticket;
import cp.campus.eventos.entity.Evento;
import cp.campus.eventos.entity.Usuario;
import cp.campus.eventos.repository.TicketRepository;
import cp.campus.eventos.repository.EventoRepository;
import cp.campus.eventos.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional(readOnly = true)
public class TicketService {

    private final AsistenteRepository asistenteRepository;

    private final TicketRepository ticketRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;

    public TicketService(
            AsistenteRepository asistenteRepository,
            TicketRepository ticketRepository,
            EventoRepository eventoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.asistenteRepository = asistenteRepository;
        this.ticketRepository = ticketRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public TicketResponse crear(
            @NotNull @Valid TicketRequest request
    ) {
        Usuario usuario = usuarioActual();
        Evento evento = eventoRepository.buscarParaVenta(request.eventoId())
                .orElseThrow(() -> new IllegalArgumentException("Evento inexistente"));
        Asistente asistente = asistenteRepository.findById(request.asistenteId())
                .orElseThrow(() -> new IllegalArgumentException("Asistente inexistente"));
        if (!esAdmin() && !usuario.getEmail().equalsIgnoreCase(asistente.getEmail())) {
            throw new org.springframework.security.access.AccessDeniedException("El asistente no corresponde a la cuenta");
        }
        Ticket ticket = evento.venderTicket(asistente, request.tipo());
        ticket.asignarComprador(usuario);
        return toResponse(ticketRepository.save(ticket));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<TicketResponse> listar() {
        return ticketRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public Optional<TicketResponse> buscarPorId(
            @NotNull @Positive Long id
    ) {
        Usuario usuario = usuarioActual();

        if (esAdmin()) {
            return ticketRepository.findById(id)
                    .map(this::toResponse);
        }

        return ticketRepository
                .findByIdAndUsuario_Id(id, usuario.getId())
                .map(this::toResponse);
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public List<TicketResponse> listarMios() {
        Usuario usuario = usuarioActual();

        return ticketRepository.findByUsuario_Id(usuario.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TicketResponse toResponse(Ticket ticket) {
        Asistente asistente = ticket.getAsistente();
        return new TicketResponse(
                ticket.getId(), ticket.getCodigo(), ticket.getTipo(), ticket.getPrecio(),
                ticket.getFechaCompra(), ticket.getEstado(), ticket.getEvento().getId(),
                ticket.getEvento().getNombre(), asistente.getId(),
                asistente.getNombre() + " " + asistente.getApellido()
        );
    }

    private Usuario usuarioActual() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BadCredentialsException(
                    "Autenticación requerida"
            );
        }

        Long usuarioId;
        try {
            usuarioId = Long.valueOf(authentication.getName());
        } catch (NumberFormatException exception) {
            throw new BadCredentialsException(
                    "Identidad inválida"
            );
        }

        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new BadCredentialsException(
                        "Usuario no disponible"
                ));
    }

    private boolean esAdmin() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
    }
}
