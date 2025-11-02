package back.solicitudes.Repositories;

import back.solicitudes.Models.EstadoSolicitudHistorial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EstadoSolicitudHistorialRepository extends JpaRepository<EstadoSolicitudHistorial, UUID> {
}
