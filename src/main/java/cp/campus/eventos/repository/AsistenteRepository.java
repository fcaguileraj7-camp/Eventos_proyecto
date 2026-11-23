package cp.campus.eventos.repository;

import cp.campus.eventos.entity.Asistente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AsistenteRepository extends JpaRepository<Asistente, Long> {
    Optional<Asistente> findByDocumento(String documento);

    Optional<Asistente> findByEmail(String email);
}
