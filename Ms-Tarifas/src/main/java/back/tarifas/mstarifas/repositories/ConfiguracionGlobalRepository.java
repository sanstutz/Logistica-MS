package back.tarifas.mstarifas.repositories;

import back.tarifas.mstarifas.models.ConfiguracionGlobal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConfiguracionGlobalRepository extends JpaRepository<ConfiguracionGlobal, UUID> {
    Optional<List<ConfiguracionGlobal>> findByClave(String clave);

    @Query("SELECT c FROM ConfiguracionGlobal c WHERE c.vigenteDesde <= :fecha AND (c.vigenteHasta IS NULL OR c.vigenteHasta >= :fecha)")
    List<ConfiguracionGlobal> findAllVigentes(@Param("fecha") LocalDate fecha);

    @Query("SELECT c FROM ConfiguracionGlobal c WHERE c.clave = :clave AND c.vigenteDesde <= :fecha AND (c.vigenteHasta IS NULL OR c.vigenteHasta >= :fecha) ORDER BY c.vigenteDesde DESC")
    List<ConfiguracionGlobal> findVigentesPorClaveOrdenadas(@Param("clave") String clave, @Param("fecha") LocalDate fecha);

    default Optional<ConfiguracionGlobal> findVigentePorClave(String clave, LocalDate fecha) {
        List<ConfiguracionGlobal> lista = findVigentesPorClaveOrdenadas(clave, fecha);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }
}