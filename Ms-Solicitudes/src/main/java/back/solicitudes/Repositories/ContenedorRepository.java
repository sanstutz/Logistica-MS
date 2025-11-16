package back.solicitudes.Repositories;

import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.EstadoContenedorEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ContenedorRepository extends JpaRepository<Contenedor, UUID> {
    List<Contenedor> findByEstadoNot(EstadoContenedorEnum estado);
    List<Contenedor> findByEstado(EstadoContenedorEnum estado);
}
