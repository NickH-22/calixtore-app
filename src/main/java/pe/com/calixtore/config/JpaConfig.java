package pe.com.calixtore.config;

import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JpaConfig {

    /**
     * Usa los nombres de tabla tal como están en db.sql (Venta, Metodo_Pago).
     * Spring los pasa a minúsculas y MySQL en Linux (Amazon RDS) distingue
     * mayúsculas, por lo que no encontraría las tablas.
     */
    @Bean
    public PhysicalNamingStrategy physicalNamingStrategy() {
        return new PhysicalNamingStrategyStandardImpl();
    }
}
