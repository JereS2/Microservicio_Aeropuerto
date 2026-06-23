package cl.fjf.torrecontrol.repository;

import cl.fjf.torrecontrol.model.Pista;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PistaRepository extends JpaRepository<Pista, Long> {

    // Cuenta cuántas pistas están operativas — usado por la Regla 3 (siempre debe quedar al menos 1)
    long countByEstadoPistaTrue();

    // Cuenta cuántas pistas están en mantenimiento
    long countByEstadoPistaFalse();
}
