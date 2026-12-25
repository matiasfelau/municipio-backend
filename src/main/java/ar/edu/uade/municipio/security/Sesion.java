package ar.edu.uade.municipio.security;

import org.springframework.security.access.AccessDeniedException;

/**
 * Quién hace el pedido, según su token.
 *
 * @param sujeto documento del vecino o legajo del empleado
 * @param idRubro sector del empleado; nulo para los vecinos
 */
public record Sesion(Rol rol, String sujeto, String documento, Integer idRubro) {

    public boolean esVecino() {
        return rol == Rol.VECINO;
    }

    /**
     * Devuelve el documento del token. Si el pedido trae otro, se rechaza; si no trae ninguno (la app a veces lo
     * pierde), alcanza con el del token.
     */
    public String documentoPropio(String documentoDelPedido) {
        String pedido = Documentos.normalizar(documentoDelPedido);
        if (!pedido.isEmpty() && !pedido.equals(documento)) {
            throw new AccessDeniedException("El documento no es el de la sesión");
        }
        return documento;
    }
}
