package ar.edu.uade.municipio.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import jakarta.servlet.DispatcherType;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableMethodSecurity
public class SeguridadConfig {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http,
            @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mapeos,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errores,
            Tokens tokens, JsonMapper json) throws Exception {
        RequestMatcher publicos = publicos(mapeos);
        AuthenticationEntryPoint sinSesion = (pedido, respuesta, causa) ->
                errores.resolveException(pedido, respuesta, null, causa);

        return http
                // Sin cookies ni formularios: el token viaja en cada pedido y no hay nada que un CSRF pueda usar
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sesiones -> sesiones.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(publicos).permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(servidor -> servidor
                        .bearerTokenResolver(new TokenDelPedido(json, tokens, publicos))
                        .authenticationEntryPoint(sinSesion)
                        .jwt(jwt -> jwt
                                .decoder(tokens.decodificador())
                                .jwtAuthenticationConverter(datos -> new SesionAutenticada(Tokens.sesion(datos)))))
                .exceptionHandling(excepciones -> excepciones.authenticationEntryPoint(sinSesion))
                .addFilterBefore(new CuerpoRepetibleFilter(publicos, errores), BearerTokenAuthenticationFilter.class)
                .build();
    }

    @Bean
    PasswordEncoder codificadorDePasswords() {
        return new BCryptPasswordEncoder();
    }

    /** Los endpoints anotados con {@link Publico}, más la salud para el healthcheck. */
    private static RequestMatcher publicos(RequestMappingHandlerMapping mapeos) {
        PathPatternRequestMatcher.Builder rutas = PathPatternRequestMatcher.withDefaults();
        List<RequestMatcher> publicos = mapeos.getHandlerMethods().entrySet().stream()
                .filter(mapeo -> mapeo.getValue().hasMethodAnnotation(Publico.class))
                .flatMap(mapeo -> mapeo.getKey().getMethodsCondition().getMethods().stream()
                        .flatMap(metodo -> mapeo.getKey().getPatternValues().stream()
                                .<RequestMatcher>map(ruta -> rutas.matcher(HttpMethod.valueOf(metodo.name()), ruta))))
                .collect(java.util.stream.Collectors.toList());
        publicos.add(rutas.matcher(HttpMethod.GET, "/actuator/health"));
        return new OrRequestMatcher(publicos);
    }
}
