package cp.campus.eventos.repository;

import cp.campus.eventos.entity.Evento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Evento e where e.id = :id")
    Optional<Evento> buscarParaVenta(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = {"tickets", "tickets.asistente"})
    Optional<Evento> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"tickets", "tickets.asistente"})
    List<Evento> findAll();
}
