package back.flota.msflota.repositories;

import back.flota.msflota.models.Transportista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
@Repository
public interface TransportistaRepository extends JpaRepository<Transportista, UUID> {
}
