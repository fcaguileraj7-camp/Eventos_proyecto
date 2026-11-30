package cp.campus.eventos.service;

import cp.campus.eventos.dto.AsistenteRequest;
import cp.campus.eventos.dto.AsistenteResponse;
import cp.campus.eventos.entity.Asistente;
import cp.campus.eventos.repository.AsistenteRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional(readOnly = true)
public class AsistenteService {

    private final AsistenteRepository asistenteRepository;

    public AsistenteService(AsistenteRepository asistenteRepository) {
        this.asistenteRepository = asistenteRepository;
    }

    @Transactional
    public AsistenteResponse crear(@NotNull @Valid AsistenteRequest request){
        Asistente asistente = new Asistente(request.nombre().strip(), request.apellido().strip(), request.documento().strip(),
                request.email().strip(), request.telefono());

        Asistente guardado = asistenteRepository.save(asistente);

        return toResponse(guardado);
    }

    public List<AsistenteResponse> listar(){
        return asistenteRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<AsistenteResponse> buscarPorId(@NotNull @Positive Long id){
        return asistenteRepository.findById(id).map(this::toResponse);
    }

    private AsistenteResponse toResponse(Asistente asistente){
        return new AsistenteResponse(
                asistente.getId(),
                asistente.getNombre(),
                asistente.getApellido(),
                asistente.getDocumento(),
                asistente.getEmail(),
                asistente.getTelefono()
        );
    }
}
