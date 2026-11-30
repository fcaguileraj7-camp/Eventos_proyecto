package cp.campus.eventos.service;

import cp.campus.eventos.dto.EventoRequest;
import cp.campus.eventos.dto.EventoResponse;
import cp.campus.eventos.entity.Evento;
import cp.campus.eventos.repository.EventoRepository;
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
public class EventoService {

    private final EventoRepository eventoRepository;

    public EventoService(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    @Transactional
    public EventoResponse crear(@NotNull @Valid EventoRequest request){
        Evento evento = new Evento(request.nombre().strip(), request.descripcion(), request.lugar().strip(),
                request.fechaHora(), request.aforo(), request.precioGeneral(), request.precioVip());

        Evento guardado = eventoRepository.save(evento);

        return toResponse(guardado);
    }

    public List<EventoResponse> listar(){
        return eventoRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<EventoResponse> buscarPorId(@NotNull @Positive Long id){
        return eventoRepository.findById(id).map(this::toResponse);
    }

    private EventoResponse toResponse(Evento evento){
        return new EventoResponse(
                evento.getId(),
                evento.getNombre(),
                evento.getDescripcion(),
                evento.getLugar(),
                evento.getFechaHora(),
                evento.getAforo(),
                evento.getPrecioGeneral(),
                evento.getPrecioVip(),
                evento.getEstado()
        );
    }
}
