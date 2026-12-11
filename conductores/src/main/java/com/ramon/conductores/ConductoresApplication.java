package com.ramon.conductores;

import com.ramon.commons.exceptions.GlobalExceptionHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(GlobalExceptionHandler.class)
public class ConductoresApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConductoresApplication.class, args);
	}

}
