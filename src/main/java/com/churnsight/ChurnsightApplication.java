package com.churnsight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación ChurnSight.
 * Al estar en el paquete raíz com.churnsight, Spring Boot 
 * escaneará automáticamente todos los subpaquetes.
 */
@SpringBootApplication
public class ChurnsightApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChurnsightApplication.class, args);
	}

}
