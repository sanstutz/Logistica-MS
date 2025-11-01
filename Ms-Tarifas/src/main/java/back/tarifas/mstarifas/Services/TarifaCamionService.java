package back.tarifas.mstarifas.Services;

import back.tarifas.mstarifas.Models.TarifaCamion;
import back.tarifas.mstarifas.Repositories.TarifaCamionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TarifaCamionService {
    @Autowired
    private TarifaCamionRepository tarifaCamionRepository;

    public TarifaCamion findById(long id) {
        return tarifaCamionRepository.findById(id).orElse(null);
    }
    public List<TarifaCamion> findAll() {
        return tarifaCamionRepository.findAll();
    }

    public TarifaCamion save(TarifaCamion tarifaCamion) {
        return tarifaCamionRepository.save(tarifaCamion);
    }

    public void deleteById(long id) {
        tarifaCamionRepository.deleteById(id);
    }

}
