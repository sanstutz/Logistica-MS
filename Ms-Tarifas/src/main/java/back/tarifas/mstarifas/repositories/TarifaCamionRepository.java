package back.tarifas.mstarifas.repositories;

import back.tarifas.mstarifas.models.TarifaCamion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TarifaCamionRepository extends JpaRepository<TarifaCamion, UUID> {

	@Query("SELECT t FROM TarifaCamion t WHERE t.fechaVigenciaDesde <= :fecha AND (t.fechaVigenciaHasta IS NULL OR t.fechaVigenciaHasta >= :fecha)")
	List<TarifaCamion> findAllVigentes(@Param("fecha") LocalDate fecha);

	@Query("SELECT t FROM TarifaCamion t WHERE t.camionId = :camionId AND t.fechaVigenciaDesde <= :fecha AND (t.fechaVigenciaHasta IS NULL OR t.fechaVigenciaHasta >= :fecha) ORDER BY t.fechaVigenciaDesde DESC")
	List<TarifaCamion> findVigentesPorCamionOrdenadas(@Param("camionId") UUID camionId, @Param("fecha") LocalDate fecha);

	default Optional<TarifaCamion> findVigentePorCamion(UUID camionId, LocalDate fecha) {
		List<TarifaCamion> lista = findVigentesPorCamionOrdenadas(camionId, fecha);
		return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
	}
}