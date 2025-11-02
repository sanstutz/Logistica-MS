package back.solicitudes.Repositories;

import back.solicitudes.Models.ContenedorMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ContenedorMovimientoRepository extends JpaRepository<ContenedorMovimiento, UUID> {
}
