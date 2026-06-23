package cl.fjf.personal.repository;

import cl.fjf.personal.model.Personal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
// El repositorio de Personal extiende JpaRepository, lo que proporciona métodos CRUD para la entidad Personal
@Repository
public interface PersonalRepository extends JpaRepository<Personal, Long> {

}