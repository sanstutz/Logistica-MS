package back.rutas.Repositories;

import back.rutas.Models.Ruta;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface RutaRepository extends JpaRepository<Ruta, UUID>{
}
