package back.tarifas.mstarifas.Repositories;

import back.tarifas.mstarifas.Models.TarifaCamion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TarifaCamionRepository extends JpaRepository<TarifaCamion, Long> {
}
