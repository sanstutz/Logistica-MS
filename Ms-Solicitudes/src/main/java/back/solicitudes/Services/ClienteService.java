package back.solicitudes.Services;


import back.solicitudes.Models.Cliente;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.Solicitud;
import back.solicitudes.Repositories.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ClienteService {
    @Autowired
    private ClienteRepository clienteRepository;

    public List<Cliente> findAll() {
        return clienteRepository.findAll();
    }

    public Cliente findById(UUID id) {
        return clienteRepository.findById(id).orElse(null);
    }

    public List<Contenedor> getContenedoresByClienteId(UUID clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId).orElse(null);
        if (cliente != null) {
            return cliente.getContenedores();
        }
        return null;
    }

    public Cliente save(Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    public Cliente update(UUID id, Cliente clienteDetails) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            cliente.setNombre(clienteDetails.getNombre());
            cliente.setApellido(clienteDetails.getApellido());
            cliente.setRazonSocial(clienteDetails.getRazonSocial());
            cliente.setEmail(clienteDetails.getEmail());
            cliente.setTelefono(clienteDetails.getTelefono());
            return clienteRepository.save(cliente);
        }
        return null;
    }

    public Cliente partialUpdate(UUID id, Cliente clienteDetails) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            if (clienteDetails.getNombre() != null) {
                cliente.setNombre(clienteDetails.getNombre());
            }
            if (clienteDetails.getApellido() != null) {
                cliente.setApellido(clienteDetails.getApellido());
            }
            if (clienteDetails.getRazonSocial() != null) {
                cliente.setRazonSocial(clienteDetails.getRazonSocial());
            }
            if (clienteDetails.getEmail() != null) {
                cliente.setEmail(clienteDetails.getEmail());
            }
            if (clienteDetails.getTelefono() != null) {
                cliente.setTelefono(clienteDetails.getTelefono());
            }
            return clienteRepository.save(cliente);
        }
        return null;
    }

    public void deleteById(UUID id) {
        clienteRepository.deleteById(id);
    }

    public List<Solicitud> getSolicitudesByClienteId(UUID id) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            return cliente.getSolicitudes();
        }
        return null;
    }
}
