package cl.fjf.aviones.service;

import java.util.List;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import cl.fjf.aviones.exception.AvionEnVueloException;
import cl.fjf.aviones.exception.AvionNoEncontradoException;
import cl.fjf.aviones.exception.AvionRequiereMantenimientoException;
import cl.fjf.aviones.exception.FlotaMaximaAlcanzadaException;
import cl.fjf.aviones.exception.HorasDeVueloInvalidasException;
import cl.fjf.aviones.model.Avion;
import cl.fjf.aviones.repository.AvionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

// Contiene toda la lógica de negocio de los aviones.
// @Transactional garantiza que si algo falla a mitad de una operación,
// la base de datos vuelve al estado anterior (atomicidad).
@Service
@Transactional
@RequiredArgsConstructor
public class AvionService {

    // Regla 2: límite de horas de vuelo antes de requerir mantenimiento
    private static final double LIMITE_HORAS_MANTENIMIENTO = 1000.0;

    // Regla 4: máximo de aviones que pueden estar en vuelo al mismo tiempo
    private static final long MAX_AVIONES_EN_VUELO = 5;

    private final AvionRepository avionRepository;

    public List<Avion> listAviones() {
        return avionRepository.findAll();
    }

    // Lanza excepción si no existe: el controller ya no necesita chequear null
    public Avion getAvionById(@NonNull Long id) {
        return avionRepository.findById(id)
                .orElseThrow(() -> new AvionNoEncontradoException(id));
    }

    // REGLA 3: un avión nuevo debe ingresar al sistema con 0 horas de vuelo.
    // El historial de horas lo controla el sistema, no el usuario.
    public Avion createAvion(@NonNull Avion avion) {
        if (avion.getHorasVuelo() != 0) {
            throw new HorasDeVueloInvalidasException(avion.getHorasVuelo());
        }
        avion.setEstadoAvion(true);
        return avionRepository.save(avion);
    }

    // REGLA 1: no se puede eliminar un avión que está en vuelo (estadoAvion = false).
    // Borrar del sistema un avión con pasajeros a bordo es un error crítico.
    public void deleteAvion(@NonNull Long id) {
        Avion avion = avionRepository.findById(id)
                .orElseThrow(() -> new AvionNoEncontradoException(id));

        if (!avion.isEstadoAvion()) {
            throw new AvionEnVueloException(id);
        }
        avionRepository.deleteById(id);
    }

    // REGLA 2 (aterrizaje): si el avión superó el límite de horas, no puede quedar
    //   como "disponible" al aterrizar — debe pasar por mantenimiento primero.
    // REGLA 4 (despegue): si ya hay MAX_AVIONES_EN_VUELO en el aire, este no puede salir.
    //   El aeropuerto tiene un cupo operativo máximo.
    public Avion toggleEstadoAvion(@NonNull Long id) {
        Avion avion = avionRepository.findById(id)
                .orElseThrow(() -> new AvionNoEncontradoException(id));

        boolean estaDisponible = avion.isEstadoAvion(); // true = disponible, false = en vuelo

        if (estaDisponible) {
            // Quiere despegar: verificar cupo de flota (Regla 4)
            long enVuelo = avionRepository.countByEstadoAvionFalse();
            if (enVuelo >= MAX_AVIONES_EN_VUELO) {
                throw new FlotaMaximaAlcanzadaException(enVuelo, MAX_AVIONES_EN_VUELO);
            }
        } else {
            // Quiere aterrizar: verificar si necesita mantenimiento (Regla 2)
            if (avion.getHorasVuelo() >= LIMITE_HORAS_MANTENIMIENTO) {
                throw new AvionRequiereMantenimientoException(id, avion.getHorasVuelo(), LIMITE_HORAS_MANTENIMIENTO);
            }
        }

        avion.setEstadoAvion(!estaDisponible);
        return avionRepository.save(avion);
    }

    public long countAvionesDisponibles() {
        return avionRepository.countByEstadoAvionTrue();
    }
}
