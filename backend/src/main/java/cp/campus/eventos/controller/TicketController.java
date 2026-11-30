package cp.campus.eventos.controller;

import cp.campus.eventos.dto.TicketRequest;
import cp.campus.eventos.dto.TicketResponse;
import cp.campus.eventos.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@Tag(name = "Tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(
            TicketService ticketService
    ) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @Operation(summary = "Comprar un ticket")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Recurso creado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos",
                    content = @Content
            )
    })
    public ResponseEntity<TicketResponse> crear(
            @Valid @RequestBody TicketRequest request
    ) {
        TicketResponse ticket = ticketService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(ticket.id())
                .toUri();
        return ResponseEntity.created(ubicacion)
                .body(ticket);
    }

    @GetMapping
    @Operation(summary = "Listar tickets con sus detalles")
    public ResponseEntity<List<TicketResponse>> listar() {
        return ResponseEntity.ok(
                ticketService.listar()
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar un ticket por ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Recurso encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID inválido",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Recurso inexistente",
                    content = @Content
            )
    })
    public ResponseEntity<TicketResponse> buscarPorId(
            @PathVariable("id") @Positive Long id
    ) {
        return ticketService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    @GetMapping("/mios")
    @Operation(summary = "Consultar mis tickets")
    public ResponseEntity<List<TicketResponse>> listarMios() {
        return ResponseEntity.ok(
                ticketService.listarMios()
        );
    }
}
