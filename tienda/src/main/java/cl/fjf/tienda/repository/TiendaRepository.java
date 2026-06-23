package cl.fjf.tienda.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.fjf.tienda.model.Tienda;

@Repository
public interface TiendaRepository extends JpaRepository<Tienda, Long> {

}
