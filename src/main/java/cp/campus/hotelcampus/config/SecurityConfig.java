package cp.campus.hotelcampus.config;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder(){
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret-base64}") String secretBase64){
        byte[] bytes = Base64.getDecoder().decode(secretBase64);

        if(bytes.length < 32){
            throw new IllegalStateException("La clave JWT debe tener al menos 32 bytes");
        }

        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey){
        return NimbusJwtEncoder.withSecretKey(jwtSecretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey,
            @Value("${app.jwt.issuer}") String issuer,
            @Value("${app.jwt.audience}") String audience
    ){
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        var validadorBase = JwtValidators.createDefaultWithIssuer(issuer);

        var validarAudience = new JwtClaimValidator<List<String>>("aud",
                aud -> aud != null && aud.contains(audience));

        var exigirExpiracion = new JwtClaimValidator<Instant>("exp",exp->exp != null);

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        validadorBase,
                        validarAudience,
                        exigirExpiracion
                )
        );

        return  decoder;
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter(){
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();

        //"roles":["CLIENTE"]
        authorities.setAuthoritiesClaimName("roles");

        //ADMIN -> ROLE_ADMIN
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authorities);

        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter converter)throws Exception{
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/registro",
                                "/api/auth/login"
                        ).permitAll()
                        // Página web (front) abierta a todos
                        .requestMatchers("/", "/index.html", "/favicon.ico").permitAll()
                        // Consultas: cualquier usuario con sesión
                        .requestMatchers(HttpMethod.GET,
                                "/api/tipos", "/api/tipos/**",
                                "/api/habitaciones", "/api/habitaciones/**",
                                "/api/empleados", "/api/empleados/**"
                        ).hasAnyRole("CLIENTE","ADMIN")
                        // Crear catálogo: solo ADMIN
                        .requestMatchers(HttpMethod.POST,
                                "/api/tipos", "/api/habitaciones", "/api/empleados"
                        ).hasRole("ADMIN")
                        // Clientes: solo ADMIN
                        .requestMatchers("/api/clientes", "/api/clientes/**").hasRole("ADMIN")
                        // Reservas
                        .requestMatchers(HttpMethod.GET, "/api/reservas").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/reservas").hasAnyRole("CLIENTE","ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reservas/**").hasAnyRole("CLIENTE","ADMIN")
                        .anyRequest().denyAll()
                ).oauth2ResourceServer(resource -> resource
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));

        return http.build();

    }
}
