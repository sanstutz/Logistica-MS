package back.depositos.msdepositos.Repositories;

import back.depositos.msdepositos.Models.Deposito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepositoRepository extends JpaRepository<Deposito, Long> {
    Deposito findByNombre(String nombre);
}