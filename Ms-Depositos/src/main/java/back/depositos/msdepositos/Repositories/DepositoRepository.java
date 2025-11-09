package back.depositos.msdepositos.Repositories;

import back.depositos.msdepositos.Models.Deposito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepositoRepository extends JpaRepository<Deposito, Long> {

    List<Deposito> findByNombreContainingIgnoreCase(String nombre);

    List<Deposito> findByActivo(Boolean activo);

    List<Deposito> findByCiudad(String ciudad);
}