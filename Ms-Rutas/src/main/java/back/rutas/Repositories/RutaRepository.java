package back.rutas.Repositories;

import back.rutas.Models.Ruta;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


@Repository
public interface RutaRepository extends JpaRepository<Ruta, UUID> {
    @Modifying
    @Transactional
    @Query("DELETE FROM Ruta r WHERE r.id <> :rutaId AND r.solicitudId = :solicitudId")
    void deleteGroupOf(@Param("rutaId") UUID rutaId, @Param("solicitudId") UUID solicitudId);

}
