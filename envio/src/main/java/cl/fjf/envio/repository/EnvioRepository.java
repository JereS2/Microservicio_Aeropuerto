package cl.fjf.envio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import cl.fjf.envio.model.Envio;

@Repository
public interface EnvioRepository extends JpaRepository<Envio, Integer> {
}