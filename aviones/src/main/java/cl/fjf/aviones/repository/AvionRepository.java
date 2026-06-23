package cl.fjf.aviones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import cl.fjf.aviones.model.Avion;

// Esta interfaz se encarga de hablar directamente con la base de datos.
// No necesitamos escribir las consultas básicas (guardar, buscar, eliminar)
// porque ya vienen incluidas automáticamente.
public interface AvionRepository extends JpaRepository<Avion, Long> {

    // No necesita @Query: Spring Data JPA genera el SQL solo a partir del nombre del método
    long countByEstadoAvionTrue();

    // Cuenta cuántos aviones están actualmente en vuelo (estadoAvion = false → en vuelo)
    // Usado por la Regla 4: verificar cupo de flota antes de despachar un avión
    long countByEstadoAvionFalse();

}
