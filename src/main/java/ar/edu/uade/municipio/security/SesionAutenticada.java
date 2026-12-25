package ar.edu.uade.municipio.security;

import java.util.List;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class SesionAutenticada extends AbstractAuthenticationToken {

    private final transient Sesion sesion;

    SesionAutenticada(Sesion sesion) {
        super(List.of(new SimpleGrantedAuthority("ROLE_" + sesion.rol().name())));
        this.sesion = sesion;
        setAuthenticated(true);
    }

    @Override
    public Sesion getPrincipal() {
        return sesion;
    }

    @Override
    public Object getCredentials() {
        return "";
    }

    @Override
    public String getName() {
        return sesion.sujeto();
    }
}
