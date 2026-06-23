package cl.fjf.torrecontrol.service;

import cl.fjf.torrecontrol.exception.AeropuertoSinPistasOperativasException;
import cl.fjf.torrecontrol.exception.LongitudPistaInvalidaException;
import cl.fjf.torrecontrol.exception.PistaNoEncontradaException;
import cl.fjf.torrecontrol.exception.PistaOperativaException;
import cl.fjf.torrecontrol.model.Pista;
import cl.fjf.torrecontrol.repository.PistaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

// Contiene toda la lógica de negocio de la torre de control sobre las pistas del aeropuerto.
@Service
@Transactional
@RequiredArgsConstructor
public class PistaService {

    // Regla 2: longitud mínima operacional exigida por normativa de aviación civil
    private static final int LONGITUD_MINIMA_METROS = 800;

    private final PistaRepository pistaRepository;

    public List<Pista> listPistas() {
        return pistaRepository.findAll();
    }

    public Pista getPistaById(@NonNull Long id) {
        return pistaRepository.findById(id)
                .orElseThrow(() -> new PistaNoEncontradaException(id));
    }

    // REGLA 2: una pista nueva debe cumplir el mínimo operacional de 800 m.
    // Una pista más corta no puede recibir aeronaves comerciales de forma segura.
    public Pista createPista(@NonNull Pista pista) {
        if (pista.getLongitudMetros() < LONGITUD_MINIMA_METROS) {
            throw new LongitudPistaInvalidaException(pista.getLongitudMetros());
        }
        pista.setEstadoPista(true); // toda pista nueva arranca como operativa
        return pistaRepository.save(pista);
    }

    // REGLA 1: no se puede eliminar una pista que está operativa.
    // Una pista activa puede estar siendo usada por operaciones en curso.
    public void deletePista(@NonNull Long id) {
        Pista pista = pistaRepository.findById(id)
                .orElseThrow(() -> new PistaNoEncontradaException(id));

        if (pista.isEstadoPista()) {
            throw new PistaOperativaException(id);
        }
        pistaRepository.deleteById(id);
    }

    // REGLA 3 (enviar a mantenimiento): no se puede dejar el aeropuerto sin ninguna pista operativa.
    // Si solo queda una pista operativa, no puede ir a mantenimiento.
    // Volver de mantenimiento: siempre permitido — mejora la capacidad operativa.
    public Pista toggleEstadoPista(@NonNull Long id) {
        Pista pista = pistaRepository.findById(id)
                .orElseThrow(() -> new PistaNoEncontradaException(id));

        boolean estaOperativa = pista.isEstadoPista();

        if (estaOperativa) {
            // Quiere pasar a mantenimiento: verificar que no sea la última pista operativa (Regla 3)
            long operativas = pistaRepository.countByEstadoPistaTrue();
            if (operativas <= 1) {
                throw new AeropuertoSinPistasOperativasException();
            }
        }
        // Si está en mantenimiento y quiere volver a operativa: siempre permitido

        pista.setEstadoPista(!estaOperativa);
        return pistaRepository.save(pista);
    }

    public long countPistasOperativas() {
        return pistaRepository.countByEstadoPistaTrue();
    }

    public long countPistasEnMantenimiento() {
        return pistaRepository.countByEstadoPistaFalse();
    }
}
