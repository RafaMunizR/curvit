package es.seresco.paca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"es.seresco", "es.princast"})
public class Application extends SpringBootServletInitializer {
	
	/**
	 * Main.
	 * 
	 * @param args
	 *           args
	 */
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}
