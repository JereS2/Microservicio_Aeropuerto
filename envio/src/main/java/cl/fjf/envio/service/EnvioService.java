package cl.fjf.envio.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cl.fjf.envio.model.Envio;
import cl.fjf.envio.repository.EnvioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class EnvioService {

    private final EnvioRepository repository;

    public List<Envio> findAll() {
        return repository.findAll();
    }

    public Envio findById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    public Envio save(Envio envio) {
        if (envio.getTipoEnvio() == null || envio.getTipoEnvio().trim().isEmpty()) {
            throw new RuntimeException("El tipo de envío es obligatorio.");
        }
        return repository.save(envio);
    }

    public Envio update(Integer id, Envio detalles) {
        return repository.findById(id)
            .map(e -> {
                e.setTipoEnvio(detalles.getTipoEnvio());
                e.setEmpresaEnvio(detalles.getEmpresaEnvio());
                e.setCostoEnvio(detalles.getCostoEnvio());
                return repository.save(e);
            }).orElse(null);
    }

    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Error: No se encontró el envío para eliminar.");
        }
        repository.deleteById(id);
    }
}