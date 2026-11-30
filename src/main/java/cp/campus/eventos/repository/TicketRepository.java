package cp.campus.eventos.repository;

import cp.campus.eventos.entity.Ticket;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    @Override
    @EntityGraph(attributePaths = {"evento", "asistente"})
    List<Ticket> findAll();

    @Override
    @EntityGraph(attributePaths = {"evento", "asistente"})
    Optional<Ticket> findById(Long id);

    @EntityGraph(attributePaths = {"evento", "asistente"})
    Optional<Ticket> findByCodigo(String codigo);

    @EntityGraph(attributePaths = {"evento", "asistente"})
    List<Ticket> findByEvento_Id(Long eventoId);

    @EntityGraph(attributePaths = {"evento", "asistente"})
    List<Ticket> findByAsistente_Id(Long asistenteId);

    @EntityGraph(attributePaths = {"evento", "asistente"})
    Optional<Ticket> findByIdAndUsuario_Id(Long id, Long usuarioId);

    @EntityGraph(attributePaths = {"evento", "asistente"})
    List<Ticket> findByUsuario_Id(Long usuarioId);
}
