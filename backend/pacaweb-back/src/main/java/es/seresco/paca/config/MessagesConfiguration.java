package es.seresco.paca.config;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;

@Configuration
public class MessagesConfiguration {

	/**
	 * Configuracion del MessageSource para obtener los ficheros de internacionalizacion de textos.
	 * 
	 * @return messageSource.
	 */
	@Bean
	public MessageSource messageSource() {
		
		ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
		messageSource.setBasename("messages/messages");
		messageSource.setFallbackToSystemLocale(false);
		messageSource.setDefaultLocale(new Locale("es", "ES"));
		messageSource.setUseCodeAsDefaultMessage(Boolean.TRUE);
		messageSource.setAlwaysUseMessageFormat(true);
		return messageSource;
	}

}
