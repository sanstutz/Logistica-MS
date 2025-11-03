package back.tarifas.mstarifas.repositories;

import back.tarifas.mstarifas.models.ConfiguracionGlobal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConfiguracionGlobalRepository extends JpaRepository<ConfiguracionGlobal, UUID> {
    Optional<ConfiguracionGlobal> findByClave(String clave);
}