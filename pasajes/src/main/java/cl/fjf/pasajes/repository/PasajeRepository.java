package cl.fjf.pasajes.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.fjf.pasajes.model.Pasaje;

// Acceso a la base de datos. Spring genera las consultas SQL automáticamente.
@Repository
public interface PasajeRepository extends JpaRepository<Pasaje, Long> {

    // SELECT * FROM pasajes WHERE origenPasaje = ? AND destinoPasaje = ?
    List<Pasaje> findByOrigenPasajeIgnoreCaseAndDestinoPasajeIgnoreCase(String origenPasaje, String destinoPasaje);

    // SELECT * FROM pasajes WHERE fechaPasaje = ?
    List<Pasaje> findByFechaPasaje(LocalDate fechaPasaje);

    // SELECT * FROM pasajes WHERE clase = ?
    List<Pasaje> findByClaseIgnoreCase(String clase);

}
