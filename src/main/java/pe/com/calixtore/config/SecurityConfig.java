package pe.com.calixtore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        var encoder = (DelegatingPasswordEncoder)
            PasswordEncoderFactories.createDelegatingPasswordEncoder();
        encoder.setDefaultPasswordEncoderForMatches(
            NoOpPasswordEncoder.getInstance());
        return encoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/menuprincipal", "/css/**", "/js/**", "/images/**")
                    .permitAll()
                .requestMatchers("/login").permitAll()
                .requestMatchers("/api/roles/**", "/api/usuarios/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,
                    "/api/formatos/**", "/api/franquicias/**", "/api/marcas/**",
                    "/api/lineas/**", "/api/figuras/**")
                    .hasAnyRole("ADMIN", "VENDEDOR", "ALMACEN")
                .requestMatchers(
                    "/api/formatos/**", "/api/franquicias/**", "/api/marcas/**",
                    "/api/lineas/**", "/api/figuras/**")
                    .hasAnyRole("ADMIN", "ALMACEN")
                .requestMatchers("/api/inventario/**")
                    .hasAnyRole("ADMIN", "ALMACEN")
                .requestMatchers("/api/ventas/**")
                    .hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers("/api/clientes/**", "/api/metodos-pago/**")
                    .hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers("/api/**").authenticated()
                .requestMatchers("/catalogo/**", "/clientes/**")
                    .hasAnyRole("ADMIN", "VENDEDOR", "ALMACEN")
                .requestMatchers("/inventario/**")
                    .hasAnyRole("ADMIN", "ALMACEN")
                .requestMatchers("/ventas/**", "/metodos-pago/**")
                    .hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers("/usuarios/**", "/roles/**")
                    .hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll())
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
