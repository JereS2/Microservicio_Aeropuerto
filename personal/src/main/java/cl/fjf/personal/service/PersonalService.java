package cl.fjf.personal.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.fjf.personal.model.Personal;
import cl.fjf.personal.repository.PersonalRepository;
import lombok.RequiredArgsConstructor;
// El servicio de Personal maneja la lógica de negocio relacionada con la entidad Personal, utilizando el repositorio de Personal para realizar operaciones CRUD y aplicando las reglas de negocio necesarias
@Service
// La anotación @RequiredArgsConstructor de Lombok genera un constructor con un argumento para cada campo final, lo que permite la inyección de dependencias del repositorio de Personal
@RequiredArgsConstructor
// La anotación @Transactional asegura que las operaciones de este servicio se ejecuten dentro de una transacción, lo que garantiza la integridad de los datos en caso de errores
@Transactional
public class PersonalService {
    // El servicio de Personal utiliza el repositorio de Personal para realizar operaciones CRUD
    private final PersonalRepository personalRepository;
    // El método findAll devuelve una lista de todos los registros de Personal en la base de datos
    public List<Personal> findAll() {
        return personalRepository.findAll();
    }
    // El método findById devuelve un Optional que puede contener un registro de Personal si se encuentra por su ID
    public Optional<Personal> findById(Long id) {
        return personalRepository.findById(id);
    }
    // El método save guarda un nuevo registro de Personal en la base de datos después de validar los campos obligatorios y la regla de negocio
    public Personal save(Personal personal) {
        // REGLA DE NEGOCIO: El nombre del personal es obligatorio
        if (personal.getNombre() == null || personal.getNombre().trim().isEmpty()) {
            // Si el nombre es nulo o está vacío, se lanza una excepción con un mensaje de error
            throw new RuntimeException("El nombre del personal es obligatorio.");
        }// REGLA DE NEGOCIO: El tipo de personal es obligatorio
        if (personal.getTipoPersonal() == null || personal.getTipoPersonal().trim().isEmpty()) {
            // Si el tipo de personal es nulo o está vacío, se lanza una excepción con un mensaje de error
            throw new RuntimeException("El tipo de personal es obligatorio.");
        }
        
        // REGLA DE NEGOCIO: La edad del personal debe ser mayor o igual a 18 años
        if (personal.getEdad() < 18) {
            // Si la edad es menor a 18, se lanza una excepción con un mensaje de error
            throw new RuntimeException("El personal debe ser mayor o igual a 18 años.");
        }
        return personalRepository.save(personal);
    }
    // El método update actualiza un registro de Personal existente por su ID después de validar los campos obligatorios y la regla de negocio
    public Personal update(Long id, Personal personalDetails) {
        return personalRepository.findById(id)
                .map(personal -> {
                    // REGLA DE NEGOCIO: También al actualizar
                    if (personalDetails.getNombre() == null || personalDetails.getNombre().trim().isEmpty()) {
                        // Si el nombre es nulo o está vacío, se lanza una excepción con un mensaje de error
                        throw new RuntimeException("El nombre es obligatorio para actualizar.");
                    }
                    // REGLA DE NEGOCIO: El tipo de personal es obligatorio para actualizar
                    if (personalDetails.getEdad() < 18) {
                        // Si la edad es menor a 18, se lanza una excepción con un mensaje de error
                        throw new RuntimeException("No se puede actualizar a una edad menor de 18.");
                    }
                    personal.setNombre(personalDetails.getNombre());
                    personal.setEdad(personalDetails.getEdad());
                    personal.setTipoPersonal(personalDetails.getTipoPersonal());
                    return personalRepository.save(personal);
                })// Si no se encuentra el registro de Personal con el ID proporcionado, se lanza una excepción con un mensaje de error
                .orElseThrow(() -> new RuntimeException("Personal no encontrado con id: " + id));
    }
    // El método deleteById elimina un registro de Personal por su ID después de verificar que existe
    public void deleteById(Long id) {
        // Verificar si el registro de Personal existe antes de eliminarlo
        if (!personalRepository.existsById(id)) {
            // Si no existe, se lanza una excepción con un mensaje de error
            throw new RuntimeException("Personal no encontrado con id: " + id);
        }
        personalRepository.deleteById(id);
    }
}