package back.tarifas.mstarifas.repositories;

import back.tarifas.mstarifas.models.TarifaContenedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TarifaContenedorRepository extends JpaRepository<TarifaContenedor, UUID> {

    /**
     * Devuelve todas las tarifas vigentes para la fecha actual (now between vigenteDesde y vigenteHasta, inclusivo).
     */
    @Query("SELECT t FROM TarifaContenedor t WHERE t.vigenteDesde <= :fecha AND (t.vigenteHasta IS NULL OR t.vigenteHasta >= :fecha)")
    List<TarifaContenedor> findAllVigentes(@Param("fecha") LocalDate fecha);

    /**
     * Devuelve la tarifa vigente cuyo rango cubre el volumen y peso dados.
     * Se asume que los rangos son inclusivos. Si existen múltiples coincidencias se devuelve cualquiera (usar orden si necesitas prioridad).
     */
    @Query("SELECT t FROM TarifaContenedor t " +
        "WHERE t.vigenteDesde <= :fecha AND (t.vigenteHasta IS NULL OR t.vigenteHasta >= :fecha) " +
	    "AND (:volumen BETWEEN t.rangoVolumenMin AND t.rangoVolumenMax) " +
	    "AND (:peso BETWEEN t.rangoPesoMin AND t.rangoPesoMax)")
    Optional<TarifaContenedor> findVigenteFor(@Param("volumen") Double volumen,
						    @Param("peso") Double peso,
						    @Param("fecha") LocalDate fecha);

    /**
     * Variante ordenada por fecha vigencia (más reciente primero) en caso de superposición.
     */
    @Query("SELECT t FROM TarifaContenedor t " +
	    "WHERE (:volumen BETWEEN t.rangoVolumenMin AND t.rangoVolumenMax) " +
	    "AND (:peso BETWEEN t.rangoPesoMin AND t.rangoPesoMax) " +
        "AND t.vigenteDesde <= :fecha AND (t.vigenteHasta IS NULL OR t.vigenteHasta >= :fecha) " +
	    "ORDER BY t.vigenteDesde DESC")
    List<TarifaContenedor> findVigentesOrdenadas(@Param("volumen") Double volumen,
							@Param("peso") Double peso,
							@Param("fecha") LocalDate fecha);
}