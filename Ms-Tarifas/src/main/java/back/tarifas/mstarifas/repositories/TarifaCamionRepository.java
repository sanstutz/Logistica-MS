package back.tarifas.mstarifas.repositories;

import back.tarifas.mstarifas.models.TarifaCamion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TarifaCamionRepository extends JpaRepository<TarifaCamion, UUID> {
}