package es.seresco.paca.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableJpaRepositories(basePackages = { "es.seresco"})
@EntityScan(value = { "es.seresco"})
@EnableTransactionManagement
public class DataBaseConfiguration {

}
