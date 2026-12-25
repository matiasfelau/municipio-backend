package ar.edu.uade.municipio.security;

import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * El único lugar donde se busca la credencial: la cabecera {@code Authorization} o el cuerpo, que la trae como
 * {@code autenticacion.token} o, si es todo el cuerpo, como {@code token}.
 */
class TokenDelPedido implements BearerTokenResolver {

    private record Credencial(String token) {
    }

    private record Cuerpo(Credencial autenticacion, String token) {
    }

    private final BearerTokenResolver cabecera = new DefaultBearerTokenResolver();
    private final JsonMapper json;
    private final Tokens tokens;
    private final RequestMatcher publicos;

    TokenDelPedido(JsonMapper json, Tokens tokens, RequestMatcher publicos) {
        this.json = json;
        this.tokens = tokens;
        this.publicos = publicos;
    }

    @Override
    public String resolve(HttpServletRequest pedido) {
        String token = cabecera.resolve(pedido);
        if (token == null && pedido.getAttribute(CuerpoRepetibleFilter.CUERPO) instanceof byte[] cuerpo) {
            token = delCuerpo(cuerpo);
        }
        if (token == null || token.isBlank()) {
            return null;
        }
        // En un endpoint público un token vencido no impide pasar: simplemente no identifica a nadie
        return publicos.matches(pedido) && !tokens.esValido(token) ? null : token;
    }

    private String delCuerpo(byte[] bytes) {
        try {
            Cuerpo cuerpo = json.readValue(bytes, Cuerpo.class);
            if (cuerpo == null) {
                return null;
            }
            return cuerpo.autenticacion() != null ? cuerpo.autenticacion().token() : cuerpo.token();
        } catch (JacksonException e) {
            return null;
        }
    }
}
