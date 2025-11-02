package back.flota.msflota.repositories;

import back.flota.msflota.models.EstadoCamion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstadoCamionRepository extends JpaRepository<EstadoCamion, Long> {
}
