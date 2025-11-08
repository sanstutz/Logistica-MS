package back.solicitudes.Repositories;

import back.solicitudes.Models.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, UUID> {
    Boolean existsByEmail(String email);
    Boolean existsByKeycloakId(UUID keycloakId);
}
