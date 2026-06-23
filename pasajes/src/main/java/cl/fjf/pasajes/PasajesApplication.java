package cl.fjf.pasajes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Punto de entrada del microservicio de Pasajes.
// Al ejecutar esta clase, Spring arranca todo el servidor y deja la API lista para recibir peticiones.
@SpringBootApplication
public class PasajesApplication {

	public static void main(String[] args) {
		SpringApplication.run(PasajesApplication.class, args);
	}

}
