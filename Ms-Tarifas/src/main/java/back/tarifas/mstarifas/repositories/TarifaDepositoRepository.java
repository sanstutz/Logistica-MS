package back.tarifas.mstarifas.repositories;

import back.tarifas.mstarifas.models.TarifaDeposito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TarifaDepositoRepository extends JpaRepository<TarifaDeposito, UUID> {

	@Query("SELECT t FROM TarifaDeposito t WHERE t.fechaVigenciaDesde <= :fecha AND (t.fechaVigenciaHasta IS NULL OR t.fechaVigenciaHasta >= :fecha)")
	List<TarifaDeposito> findAllVigentes(@Param("fecha") LocalDate fecha);

	@Query("SELECT t FROM TarifaDeposito t WHERE t.depositoId = :depositoId AND t.fechaVigenciaDesde <= :fecha AND (t.fechaVigenciaHasta IS NULL OR t.fechaVigenciaHasta >= :fecha) ORDER BY t.fechaVigenciaDesde DESC")
	List<TarifaDeposito> findVigentesPorDepositoOrdenadas(@Param("depositoId") UUID depositoId, @Param("fecha") LocalDate fecha);

	default Optional<TarifaDeposito> findVigentePorDeposito(UUID depositoId, LocalDate fecha) {
		List<TarifaDeposito> lista = findVigentesPorDepositoOrdenadas(depositoId, fecha);
		return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
	}
}