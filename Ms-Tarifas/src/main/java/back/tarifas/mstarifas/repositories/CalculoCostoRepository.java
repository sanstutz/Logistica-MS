package back.tarifas.mstarifas.repositories;

import back.tarifas.mstarifas.models.CalculoCosto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CalculoCostoRepository extends JpaRepository<CalculoCosto, UUID> {
    List<CalculoCosto> findBySolicitudId(UUID solicitudId);
}