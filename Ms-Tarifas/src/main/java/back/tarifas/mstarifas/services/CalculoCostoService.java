package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.CalculoCosto;
import back.tarifas.mstarifas.models.TipoCalculo;
import back.tarifas.mstarifas.repositories.CalculoCostoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CalculoCostoService {
    @Autowired
    private CalculoCostoRepository repository;

    public CalculoCosto save(CalculoCosto calculo) { return repository.save(calculo); }

    public CalculoCosto findById(UUID id) { return repository.findById(id).orElse(null); }

    public List<CalculoCosto> findBySolicitud(UUID solicitudId) {
        return repository.findBySolicitudId(solicitudId);
    }

    public List<TipoCalculo> getTiposCalculo() {
        return List.of(TipoCalculo.values());
    }

    // Aquí podrías implementar la lógica para calcular el costo estimado o real
    // dependiendo del tipo de cálculo.
}