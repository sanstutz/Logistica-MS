package back.rutas.Repositories;

import java.util.List;
import java.util.UUID;

import back.rutas.Models.EstadoTramo;
import org.springframework.data.jpa.repository.JpaRepository;

import back.rutas.Models.Tramo;

public interface TramoRepository extends JpaRepository<Tramo, UUID> {
    List<Tramo> findByCamionIdIn(List<UUID> camionIds);
}
