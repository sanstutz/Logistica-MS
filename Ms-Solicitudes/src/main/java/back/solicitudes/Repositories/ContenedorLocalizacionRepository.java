package back.solicitudes.Repositories;

import back.solicitudes.Models.ContenedorLocalizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ContenedorLocalizacionRepository extends JpaRepository<ContenedorLocalizacion, UUID> {
}
