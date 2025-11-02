package back.solicitudes.Repositories;

import back.solicitudes.Models.Contenedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ContenedorRepository extends JpaRepository<Contenedor, UUID> {
}
