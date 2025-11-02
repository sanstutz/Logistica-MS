package back.rutas.Repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import back.rutas.Models.TipoTramo;

public interface TipoTramoRepository extends JpaRepository<TipoTramo, Integer> {
    public Optional<TipoTramo> findByNombreIgnoreCase(String nombre);
}
