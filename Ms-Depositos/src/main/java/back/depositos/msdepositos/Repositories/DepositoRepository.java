package back.depositos.msdepositos.Repositories;

import back.depositos.msdepositos.Models.Deposito;
import back.depositos.msdepositos.Models.EstadoDeposito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DepositoRepository extends JpaRepository<Deposito, UUID> {

    List<Deposito> findByNombreContainingIgnoreCase(String nombre);

    List<Deposito> findByCiudadId(UUID ciudad);

    List<Deposito> findByEstado(EstadoDeposito estado);

}