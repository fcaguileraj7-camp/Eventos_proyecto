package cp.campus.eventos.controller;

import cp.campus.eventos.dto.AsistenteRequest;
import cp.campus.eventos.dto.AsistenteResponse;
import cp.campus.eventos.service.AsistenteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/asistentes")
@Tag(name = "Asistentes")
public class AsistenteController {
    private final AsistenteService asistenteService;

    public AsistenteController(AsistenteService asistenteService) {
        this.asistenteService = asistenteService;
    }

    @PostMapping
    @Operation(summary = "Crear Asistentes")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Recurso creado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AsistenteResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos invalidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<AsistenteResponse> crear(@Valid @RequestBody AsistenteRequest request){
        AsistenteResponse resultado = asistenteService.crear(request);

        URI ubicacion = ServletUriComponentsBuilder
                .fromCurrentRequest() //URL de partida
                .path("/{id}") //añade "/{id}" a la ruta
                .buildAndExpand(resultado.id()) //Reemplaza "/{id}" por el id real
                .toUri(); //Construye un objeto URI

        return ResponseEntity.created(ubicacion).body(resultado);
    }

    @GetMapping
    @Operation(summary = "Listar Asistentes")
    public ResponseEntity<List<AsistenteResponse>> listar(){
        return ResponseEntity.ok(asistenteService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar Asistentes Por ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Recurso encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AsistenteResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID invalidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Recurso no encontrado",
                    content = @Content
            )
    })
    public ResponseEntity<AsistenteResponse> buscarPorId(@PathVariable @Positive Long id){
        return asistenteService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(()->ResponseEntity.notFound().build());
    }
}
