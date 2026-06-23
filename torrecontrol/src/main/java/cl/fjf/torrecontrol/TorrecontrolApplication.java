package cl.fjf.torrecontrol;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Punto de entrada del microservicio de Torre de Control.
// Al ejecutar esta clase, Spring arranca todo el servidor y deja la API lista para recibir peticiones.
@SpringBootApplication
public class TorrecontrolApplication {

	public static void main(String[] args) {
		SpringApplication.run(TorrecontrolApplication.class, args);
	}

}
