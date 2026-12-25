package ar.edu.uade.municipio.security;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

/** Emite y valida los tokens de sesión. */
@Component
public class Tokens {

    private static final String EMISOR = "municipio-backend";
    private static final String AUDIENCIA = "municipio-app";
    private static final Duration VIGENCIA = Duration.ofHours(24);
    private static final int BYTES_MINIMOS = 32;

    private final Clock reloj;
    private final JwtEncoder codificador;
    private final NimbusJwtDecoder decodificador;

    public Tokens(@Value("${JWT_SECRET}") String secreto, Clock reloj) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < BYTES_MINIMOS) {
            throw new IllegalStateException("JWT_SECRET tiene que tener al menos " + BYTES_MINIMOS + " bytes");
        }
        SecretKey clave = new SecretKeySpec(bytes, "HmacSHA256");
        this.reloj = reloj;
        this.codificador = new NimbusJwtEncoder(new ImmutableSecret<>(clave));
        this.decodificador = NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build();
        this.decodificador.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(EMISOR),
                new JwtClaimValidator<List<String>>(JwtClaimNames.AUD,
                        audiencias -> audiencias != null && audiencias.contains(AUDIENCIA))));
    }

    public String emitir(Sesion sesion) {
        Instant ahora = reloj.instant();
        JwtClaimsSet.Builder datos = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .audience(List.of(AUDIENCIA))
                .subject(sesion.sujeto())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(VIGENCIA))
                .claim("rol", sesion.rol().name())
                .claim("documento", sesion.documento());
        if (sesion.idRubro() != null) {
            datos.claim("sector", sesion.idRubro());
        }
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return codificador.encode(JwtEncoderParameters.from(cabecera, datos.build())).getTokenValue();
    }

    JwtDecoder decodificador() {
        return decodificador;
    }

    boolean esValido(String token) {
        try {
            decodificador.decode(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    static Sesion sesion(Jwt jwt) {
        Number sector = jwt.getClaim("sector");
        return new Sesion(Rol.valueOf(jwt.getClaimAsString("rol")), jwt.getSubject(),
                jwt.getClaimAsString("documento"), sector == null ? null : sector.intValue());
    }
}
