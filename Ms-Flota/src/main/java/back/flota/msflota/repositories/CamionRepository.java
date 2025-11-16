package back.flota.msflota.repositories;

import back.flota.msflota.models.Camion;
import back.flota.msflota.models.EstadoCamion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CamionRepository extends JpaRepository<Camion, UUID> {

    List<Camion> findByEstado(EstadoCamion disponible);
}
