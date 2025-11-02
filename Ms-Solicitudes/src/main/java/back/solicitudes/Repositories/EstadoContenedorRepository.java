package back.solicitudes.Repositories;

import back.solicitudes.Models.ContenedorMovimiento;
import back.solicitudes.Models.EstadoContenedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstadoContenedorRepository extends JpaRepository<EstadoContenedor, Long> {
}
