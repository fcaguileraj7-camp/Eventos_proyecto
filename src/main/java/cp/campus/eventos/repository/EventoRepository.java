package cp.campus.eventos.repository;

import cp.campus.eventos.entity.Evento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {
    @Override
    @EntityGraph(attributePaths = {"tickets", "tickets.asistente"})
    Optional<Evento> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"tickets", "tickets.asistente"})
    List<Evento> findAll();
}
